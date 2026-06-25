package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.service.CourseService;
import br.edu.univille.courseflow.service.EnrollmentService;
import br.edu.univille.courseflow.service.StudentService;
import br.edu.univille.courseflow.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;

    public HomeController(StudentService studentService,
                          CourseService courseService,
                          TeacherService teacherService,
                          EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("studentsCount", studentService.findAll().size());
        model.addAttribute("coursesCount", courseService.findAll().size());
        model.addAttribute("teachersCount", teacherService.findAll().size());
        model.addAttribute("enrollmentsCount", enrollmentService.findAll().size());
        model.addAttribute("recentEnrollments",
            enrollmentService.findAll().stream()
                .sorted((a, b) -> Long.compare(
                    b.getId() == null ? 0 : b.getId(),
                    a.getId() == null ? 0 : a.getId()))
                .limit(5)
                .toList());
        return "index";
    }
}
