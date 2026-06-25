package br.edu.univille.courseflow.repository;

import br.edu.univille.courseflow.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT COALESCE(c.category, 'Uncategorized'), COUNT(c) FROM Course c GROUP BY c.category")
    List<Object[]> countByCategory();
}
