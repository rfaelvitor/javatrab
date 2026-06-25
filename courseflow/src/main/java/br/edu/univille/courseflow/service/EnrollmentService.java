package br.edu.univille.courseflow.service;

import br.edu.univille.courseflow.entity.Enrollment;
import br.edu.univille.courseflow.repository.EnrollmentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository repository,
                             StudentService studentService,
                             CourseService courseService) {
        this.repository = repository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Enrollment findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment not found: " + id));
    }

    public Enrollment save(Long id, Long studentId, Long courseId, Enrollment.Status status) {
        Enrollment enrollment = (id != null) ? findById(id) : new Enrollment();

        if (id == null && repository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalArgumentException("Student is already enrolled in this course");
        }

        enrollment.setStudent(studentService.findById(studentId));
        enrollment.setCourse(courseService.findById(courseId));
        if (status != null) enrollment.setStatus(status);
        if (enrollment.getEnrollmentDate() == null) enrollment.setEnrollmentDate(LocalDate.now());
        return repository.save(enrollment);
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Enrollment not found: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Object[]> countPerCourse() {
        return repository.countPerCourse();
    }
}
