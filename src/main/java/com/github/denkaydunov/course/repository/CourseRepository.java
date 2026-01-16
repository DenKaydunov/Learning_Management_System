package com.github.denkaydunov.course.repository;

import com.github.denkaydunov.course.model.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {

  @EntityGraph(attributePaths = {"lessons"})
  List<Course> findAll();

  @EntityGraph(attributePaths = {"lessons"})
  Optional<Course> findById(UUID id);
}