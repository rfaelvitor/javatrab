package br.edu.univille.courseflow.service;

import br.edu.univille.courseflow.entity.Course;
import br.edu.univille.courseflow.repository.CourseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseService {

    private final CourseRepository repository;
    private final TeacherService teacherService;

    public CourseService(CourseRepository repository, TeacherService teacherService) {
        this.repository = repository;
        this.teacherService = teacherService;
    }

    @Transactional(readOnly = true)
    public List<Course> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Course findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Course not found: " + id));
    }

    public Course save(Course course, Long teacherId) {
        if (teacherId != null) {
            course.setTeacher(teacherService.findById(teacherId));
        } else {
            course.setTeacher(null);
        }
        return repository.save(course);
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Course not found: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Object[]> countByCategory() {
        return repository.countByCategory();
    }
}
