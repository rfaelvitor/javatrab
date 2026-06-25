package br.edu.univille.courseflow.controller;

import br.edu.univille.courseflow.entity.Teacher;
import br.edu.univille.courseflow.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teachers")
public class TeacherController {

    private final TeacherService service;

    public TeacherController(TeacherService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        if (!model.containsAttribute("teacher")) {
            model.addAttribute("teacher", new Teacher());
        }
        List<Teacher> teachers = service.findAll();
        model.addAttribute("teachers", teachers);

        // FIX: monta o mapa de contagem de cursos DENTRO da transação (via service),
        // evitando LazyInitializationException no template Thymeleaf.
        Map<Long, Integer> counts = service.getCourseCountPerTeacher();
        model.addAttribute("teacherCourseCounts", counts);

        return "teachers";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("teacher") Teacher teacher,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("teachers", service.findAll());
            model.addAttribute("teacherCourseCounts", service.getCourseCountPerTeacher());
            return "teachers";
        }
        boolean isNew = teacher.getId() == null;
        service.save(teacher);
        redirect.addFlashAttribute("flashSuccess", isNew ? "Teacher created." : "Teacher updated.");
        return "redirect:/teachers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.deleteById(id);
        redirect.addFlashAttribute("flashSuccess", "Teacher deleted.");
        return "redirect:/teachers";
    }
}
