package com.github.denkaydunov.student.service;

import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.exception.StudentException;
import com.github.denkaydunov.student.mapper.StudentMapper;
import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.model.StudentDto;
import com.github.denkaydunov.student.repository.StudentRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class StudentService {

  private final StudentRepository repository;
  private final StudentMapper mapper;

  public List<StudentDto> findAll() {
    return repository.findAll().stream()
        .map(mapper::toDto)
        .toList();
  }

  public StudentDto findById(UUID id) {
    return repository.findById(id)
        .map(mapper::toDto)
        .orElseThrow(() -> new StudentException.NotFound(id));
  }

  public Student findByIdWithLock(UUID id) {
    return repository.findByIdWithLock(id)
        .orElseThrow(() -> new StudentException.NotFound(id));
  }

  @Transactional
  public StudentDto create(@NonNull @Valid final StudentDto dto) {
    isExistsByEmail(dto);
    Student student = mapper.toEntity(dto);
    repository.save(student);
    log.info("Student created: {}", student);
    return mapper.toDto(student);
  }

  private void isExistsByEmail(@NotNull StudentDto dto) {
    String email = dto.getEmail();
    if (repository.existsByEmail(email)) {
      throw new StudentException.AlreadyExists(email);
    }
  }

  public StudentDto update(UUID id, StudentDto dto) {
    Student student = repository.findById(id)
        .orElseThrow(() -> new RuntimeException("Not found"));
    mapper.updateEntityFromDto(dto, student);
    return mapper.toDto(repository.save(student));
  }

  public Student save(Student student){
    return repository.save(student);
  }

  public void delete(UUID id) {
    repository.deleteById(id);
  }

  /**
   * Checks if the student has enough coins to purchase the course.
   * Following Rule 6 (Exception Hierarchy) and Rule 8 (Modern Java Style).
   */
  public void validateCoinsEnough(@NonNull Student student, @NonNull BigDecimal price) {
    final var currentBalance = student.getCoins();
    if (currentBalance.compareTo(price) < 0) {
      throw new StudentException.InsufficientBalance(price, currentBalance);
    }
  }

  /**
   * Checks if the student is already enrolled in the course.
   * Following Rule 6 (Exception Hierarchy) and Rule 7 (Self-Documenting Code).
   */
  public void validateNotEnrolled(@NonNull final Student student, @NonNull final Course course) {
    if (student.getCourses().contains(course)) {
      throw new StudentException.AlreadyEnrolled(course.getTitle());
    }
  }
}