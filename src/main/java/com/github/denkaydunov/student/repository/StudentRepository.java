package com.github.denkaydunov.student.repository;

import com.github.denkaydunov.student.model.Student;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, UUID> {}