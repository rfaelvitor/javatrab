package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.service.CourseService;
import br.edu.univille.courseflow.service.EnrollmentService;
import br.edu.univille.courseflow.service.StudentService;
import br.edu.univille.courseflow.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;

    public DashboardController(StudentService studentService,
                               CourseService courseService,
                               TeacherService teacherService,
                               EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long studentsCount = studentService.findAll().size();
        long coursesCount = courseService.findAll().size();
        long teachersCount = teacherService.findAll().size();
        long enrollmentsCount = enrollmentService.findAll().size();

        model.addAttribute("studentsCount", studentsCount);
        model.addAttribute("coursesCount", coursesCount);
        model.addAttribute("teachersCount", teachersCount);
        model.addAttribute("enrollmentsCount", enrollmentsCount);

        List<String> barLabels = new ArrayList<>();
        List<Long> barData = new ArrayList<>();
        for (Object[] row : enrollmentService.countPerCourse()) {
            barLabels.add((String) row[0]);
            barData.add(((Number) row[1]).longValue());
        }
        model.addAttribute("barLabels", barLabels);
        model.addAttribute("barData", barData);

        List<String> pieLabels = new ArrayList<>();
        List<Long> pieData = new ArrayList<>();
        for (Object[] row : courseService.countByCategory()) {
            pieLabels.add((String) row[0]);
            pieData.add(((Number) row[1]).longValue());
        }
        model.addAttribute("pieLabels", pieLabels);
        model.addAttribute("pieData", pieData);

        return "dashboard";
    }
}
