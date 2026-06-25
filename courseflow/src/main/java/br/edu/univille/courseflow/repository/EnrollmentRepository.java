package br.edu.univille.courseflow.repository;

import br.edu.univille.courseflow.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT e.course.name, COUNT(e) FROM Enrollment e GROUP BY e.course.name ORDER BY COUNT(e) DESC")
    List<Object[]> countPerCourse();
}
