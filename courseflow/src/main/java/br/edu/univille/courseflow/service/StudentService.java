package br.edu.univille.courseflow.service;

import br.edu.univille.courseflow.entity.Student;
import br.edu.univille.courseflow.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Student> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Student findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Student not found: " + id));
    }

    public Student save(Student student) {
        return repository.save(student);
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Student not found: " + id);
        }
        repository.deleteById(id);
    }
}
