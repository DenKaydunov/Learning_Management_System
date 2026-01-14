package com.github.denkaydunov.course.repository;

import com.github.denkaydunov.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
}