package br.edu.univille.courseflow.repository;

import br.edu.univille.courseflow.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

}