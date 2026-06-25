package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.entity.Enrollment;
import br.edu.univille.courseflow.service.CourseService;
import br.edu.univille.courseflow.service.EnrollmentService;
import br.edu.univille.courseflow.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentController(EnrollmentService enrollmentService,
                                StudentService studentService,
                                CourseService courseService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("enrollments", enrollmentService.findAll());
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("statuses", Enrollment.Status.values());
        return "enrollments";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam Long studentId,
                       @RequestParam Long courseId,
                       @RequestParam(required = false) Enrollment.Status status,
                       RedirectAttributes redirect) {
        try {
            enrollmentService.save(id, studentId, courseId, status);
            redirect.addFlashAttribute("flashSuccess",
                id == null ? "Enrollment created." : "Enrollment updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("flashError", e.getMessage());
        }
        return "redirect:/enrollments";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        enrollmentService.deleteById(id);
        redirect.addFlashAttribute("flashSuccess", "Enrollment deleted.");
        return "redirect:/enrollments";
    }
}
