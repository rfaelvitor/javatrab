package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.service.CourseService;
import br.edu.univille.courseflow.service.EnrollmentService;
import br.edu.univille.courseflow.service.StudentService;
import br.edu.univille.courseflow.service.TeacherService;
import br.edu.univille.courseflow.entity.Teacher;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    @Value("${groq.api.key}")
    private String apiKey;

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    public AiController(CourseService courseService,
                        TeacherService teacherService,
                        EnrollmentService enrollmentService,
                        StudentService studentService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
    }

    @PostMapping("/describe-course")
    public ResponseEntity<Map<String, String>> describeCourse(@RequestBody Map<String, String> body) {
        String name     = body.getOrDefault("name", "");
        String category = body.getOrDefault("category", "");
        String workload = body.getOrDefault("workload", "");

        String prompt = String.format(
                "Você é um especialista em educação. Escreva uma descrição objetiva e motivadora " +
                        "para o seguinte curso acadêmico (máximo 3 frases, em português):\n\n" +
                        "Nome: %s\nCategoria: %s\nCarga horária: %s horas\n\n" +
                        "Responda apenas com o texto da descrição, sem prefixos como 'Descrição:'.",
                name, category, workload
        );

        return ResponseEntity.ok(Map.of("description", callGroq(prompt)));
    }

    @GetMapping("/dashboard-summary")
    public ResponseEntity<Map<String, String>> dashboardSummary() {
        try {
            long students    = studentService.findAll().size();
            long teachers    = teacherService.findAll().size();
            long courses     = courseService.findAll().size();
            long enrollments = enrollmentService.findAll().size();

            String topCourses = "sem dados";
            try {
                var result = enrollmentService.countPerCourse();
                if (result != null && !result.isEmpty()) {
                    topCourses = result.stream()
                            .limit(3)
                            .map(r -> r[0] + " (" + r[1] + " matrículas)")
                            .collect(Collectors.joining(", "));
                }
            } catch (Exception e) {
                log.warn("Erro ao buscar top courses: {}", e.getMessage());
            }

            long emptyCourses = courseService.findAll().stream()
                    .filter(c -> c.getEnrollments().isEmpty())
                    .count();

            String prompt = String.format(
                    "Você é um assistente acadêmico. Com base nos dados abaixo de uma plataforma de cursos, " +
                            "escreva um parágrafo curto (2 a 4 frases) em português com insights úteis para o administrador. " +
                            "Seja direto e destaque pontos de atenção se houver.\n\n" +
                            "Dados:\n- Alunos: %d\n- Professores: %d\n- Cursos: %d\n- Matrículas: %d\n" +
                            "- Cursos mais populares: %s\n- Cursos sem alunos: %d\n\nResponda só com o parágrafo.",
                    students, teachers, courses, enrollments,
                    topCourses, emptyCourses
            );

            log.info("Dashboard summary chamando Groq");
            return ResponseEntity.ok(Map.of("summary", callGroq(prompt)));

        } catch (Exception e) {
            log.error("Erro em dashboardSummary: {}", e.getMessage(), e);
            return ResponseEntity.ok(Map.of("summary", "Plataforma com " + studentService.findAll().size() +
                    " alunos, " + teacherService.findAll().size() + " professores e " +
                    courseService.findAll().size() + " cursos."));
        }
    }

    @GetMapping("/study-plan/{teacherId}")
    public ResponseEntity<Map<String, String>> studyPlan(@PathVariable Long teacherId) {
        Teacher teacher = teacherService.findById(teacherId);

        String currentCourses = teacher.getCourses().stream()
                .map(c -> c.getName() + (c.getCategory() != null ? " [" + c.getCategory() + "]" : ""))
                .collect(Collectors.joining(", "));

        String prompt = String.format(
                "Você é um especialista em currículo acadêmico. Crie um plano de estudos resumido " +
                        "(ementa com 5 a 7 tópicos em lista com marcadores) para um novo curso que o professor " +
                        "abaixo poderia ministrar. Responda em português.\n\n" +
                        "Professor: %s\nEspecialidade: %s\nCursos atuais: %s\n\n" +
                        "Formato da resposta:\n**Nome do curso:** <nome>\n\nTópicos da ementa:",
                teacher.getName(),
                teacher.getSpecialty() != null ? teacher.getSpecialty() : "não informada",
                currentCourses.isEmpty() ? "nenhum ainda" : currentCourses
        );

        return ResponseEntity.ok(Map.of("plan", callGroq(prompt)));
    }

    private String callGroq(String prompt) {
        try {
            String requestBody = mapper.writeValueAsString(Map.of(
                    "model", "llama-3.1-8b-instant",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "max_tokens", 400,
                    "temperature", 0.7
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            log.info("Groq response status: {}", response.statusCode());

            if (response.statusCode() != 200) {
                log.error("Groq error body: {}", response.body());
                return "Erro da API Groq (status " + response.statusCode() + "). Verifique sua chave em console.groq.com.";
            }

            JsonNode root = mapper.readTree(response.body());
            return root.path("choices").get(0)
                    .path("message").path("content").asText().trim();

        } catch (Exception e) {
            log.error("Falha ao chamar Groq: {}", e.getMessage(), e);
            return "Não foi possível conectar à IA. Verifique o console do Spring Boot para detalhes.";
        }
    }
}