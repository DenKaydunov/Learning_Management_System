package com.github.denkaydunov.course.repository;

import com.github.denkaydunov.course.model.Course;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;

public interface CourseRepository extends JpaRepository<Course, UUID> {

  @EntityGraph(attributePaths = {"lessons", "students"})
  List<Course> findAll();

  @EntityGraph(attributePaths = {"lessons", "students"})
  Optional<Course> findById(UUID id);

  @EntityGraph(attributePaths = {"lessons"})
  @Query("SELECT c FROM Course c JOIN c.settings s WHERE s.startDate >= :start AND s.startDate < :end")
  List<Course> findAllByStartDateBetween(LocalDateTime start, LocalDateTime end);
}