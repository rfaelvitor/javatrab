package br.edu.univille.courseflow.service;

import br.edu.univille.courseflow.entity.Teacher;
import br.edu.univille.courseflow.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeacherService {

    private final TeacherRepository repository;

    public TeacherService(TeacherRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Teacher> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Teacher findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Teacher not found: " + id));
    }

    /**
     * FIX: retorna um Map<teacherId, qtd de cursos> calculado DENTRO da transação,
     * antes de a sessão JPA fechar. Evita LazyInitializationException no template.
     */
    @Transactional(readOnly = true)
    public Map<Long, Integer> getCourseCountPerTeacher() {
        return repository.findAll().stream()
            .collect(Collectors.toMap(
                Teacher::getId,
                t -> t.getCourses().size()   // acesso seguro: ainda dentro da sessão
            ));
    }

    public Teacher save(Teacher teacher) {
        return repository.save(teacher);
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Teacher not found: " + id);
        }
        repository.deleteById(id);
    }
}
