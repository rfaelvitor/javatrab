package br.edu.univille.courseflow.repository;

import br.edu.univille.courseflow.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

}
