package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.entity.Course;
import br.edu.univille.courseflow.service.CourseService;
import br.edu.univille.courseflow.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final TeacherService teacherService;

    public CourseController(CourseService courseService, TeacherService teacherService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(Model model) {
        if (!model.containsAttribute("course")) {
            model.addAttribute("course", new Course());
        }
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("teachers", teacherService.findAll());
        return "courses";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("course") Course course,
                       BindingResult result,
                       @RequestParam(value = "teacherId", required = false) Long teacherId,
                       Model model,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("courses", courseService.findAll());
            model.addAttribute("teachers", teacherService.findAll());
            return "courses";
        }
        boolean isNew = course.getId() == null;
        courseService.save(course, teacherId);
        redirect.addFlashAttribute("flashSuccess", isNew ? "Course created." : "Course updated.");
        return "redirect:/courses";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        courseService.deleteById(id);
        redirect.addFlashAttribute("flashSuccess", "Course deleted.");
        return "redirect:/courses";
    }
}
