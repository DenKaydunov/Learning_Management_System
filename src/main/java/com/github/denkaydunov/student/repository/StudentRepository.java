package com.github.denkaydunov.student.repository;

import com.github.denkaydunov.student.model.Student;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, UUID> {

  boolean existsByEmail(@NonNull String email);

  /** We use blocking at BD level to avoid problems while simultaneously buying
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT s FROM Student s WHERE s.id = :id")
  Optional<Student> findByIdWithLock(UUID id);
}