package com.github.denkaydunov.student.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.denkaydunov.student.mapper.StudentMapper;
import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.model.StudentDTO;
import com.github.denkaydunov.student.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentMapper mapper;

  @InjectMocks
  private StudentService service;

  private Student student;
  private StudentDTO studentDTO;
  private UUID studentId;

  @BeforeEach
  void setUp() {
    studentId = UUID.randomUUID();
    student = Student.builder()
        .id(studentId)
        .firstName("John")
        .lastName("Doe")
        .email("john.doe@example.com")
        .dateOfBirth(LocalDate.of(1990, 1, 1))
        .coins(new BigDecimal("100.00"))
        .build();

    studentDTO = StudentDTO.builder()
        .id(studentId)
        .firstName("John")
        .lastName("Doe")
        .email("john.doe@example.com")
        .dateOfBirth(LocalDate.of(1990, 1, 1))
        .coins(new BigDecimal("100.00"))
        .build();
  }

  @Test
  void findAll_ShouldReturnListOfStudents() {
    // Given
    List<Student> students = List.of(student);
    when(repository.findAll()).thenReturn(students);
    when(mapper.toDto(student)).thenReturn(studentDTO);

    // When
    List<StudentDTO> result = service.findAll();

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(studentDTO, result.getFirst());
    verify(repository).findAll();
    verify(mapper).toDto(student);
  }

  @Test
  void findAll_WhenNoStudents_ShouldReturnEmptyList() {
    // Given
    when(repository.findAll()).thenReturn(List.of());

    // When
    List<StudentDTO> result = service.findAll();

    // Then
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(repository).findAll();
    verify(mapper, never()).toDto(any());
  }

  @Test
  void findById_WhenStudentExists_ShouldReturnStudent() {
    // Given
    when(repository.findById(studentId)).thenReturn(Optional.of(student));
    when(mapper.toDto(student)).thenReturn(studentDTO);

    // When
    StudentDTO result = service.findById(studentId);

    // Then
    assertNotNull(result);
    assertEquals(studentDTO, result);
    verify(repository).findById(studentId);
    verify(mapper).toDto(student);
  }

  @Test
  void findById_WhenStudentNotFound_ShouldThrowException() {
    // Given
    UUID nonExistentId = UUID.randomUUID();
    when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

    // When & Then
    jakarta.persistence.EntityNotFoundException exception = assertThrows(
        jakarta.persistence.EntityNotFoundException.class,
        () -> service.findById(nonExistentId));

    assertNotNull(exception);
    verify(repository).findById(nonExistentId);
    verify(mapper, never()).toDto(any());
  }

  @Test
  void create_ShouldSaveAndReturnStudent() {
    // Given
    StudentDTO inputDTO = StudentDTO.builder()
        .firstName("Jane")
        .lastName("Smith")
        .email("jane.smith@example.com")
        .dateOfBirth(LocalDate.of(1995, 5, 15))
        .coins(new BigDecimal("200.00"))
        .build();

    Student savedStudent = Student.builder()
        .id(studentId)
        .firstName("Jane")
        .lastName("Smith")
        .email("jane.smith@example.com")
        .dateOfBirth(LocalDate.of(1995, 5, 15))
        .coins(new BigDecimal("200.00"))
        .build();

    StudentDTO savedDTO = StudentDTO.builder()
        .id(studentId)
        .firstName("Jane")
        .lastName("Smith")
        .email("jane.smith@example.com")
        .dateOfBirth(LocalDate.of(1995, 5, 15))
        .coins(new BigDecimal("200.00"))
        .build();

    when(mapper.toEntity(inputDTO)).thenReturn(savedStudent);
    when(repository.save(savedStudent)).thenReturn(savedStudent);
    when(mapper.toDto(savedStudent)).thenReturn(savedDTO);

    // When
    StudentDTO result = service.create(inputDTO);

    // Then
    assertNotNull(result);
    assertEquals(savedDTO, result);
    verify(mapper).toEntity(inputDTO);
    verify(repository).save(savedStudent);
    verify(mapper).toDto(savedStudent);
  }

  @Test
  void update_WhenStudentExists_ShouldUpdateAndReturnStudent() {
    // Given
    StudentDTO updateDTO = StudentDTO.builder()
        .firstName("Updated")
        .lastName("Name")
        .email("updated@example.com")
        .dateOfBirth(LocalDate.of(1992, 3, 20))
        .coins(new BigDecimal("150.00"))
        .build();

    Student updatedStudent = Student.builder()
        .id(studentId)
        .firstName("Updated")
        .lastName("Name")
        .email("updated@example.com")
        .dateOfBirth(LocalDate.of(1992, 3, 20))
        .coins(new BigDecimal("150.00"))
        .build();

    StudentDTO updatedDTO = StudentDTO.builder()
        .id(studentId)
        .firstName("Updated")
        .lastName("Name")
        .email("updated@example.com")
        .dateOfBirth(LocalDate.of(1992, 3, 20))
        .coins(new BigDecimal("150.00"))
        .build();

    when(repository.findById(studentId)).thenReturn(Optional.of(student));
    when(repository.save(any(Student.class))).thenReturn(updatedStudent);
    when(mapper.toDto(updatedStudent)).thenReturn(updatedDTO);

    // When
    StudentDTO result = service.update(studentId, updateDTO);

    // Then
    assertNotNull(result);
    assertEquals(updatedDTO, result);
    verify(repository).findById(studentId);
    verify(mapper).updateEntityFromDto(updateDTO, student);
    verify(repository).save(student);
    verify(mapper).toDto(updatedStudent);
  }

  @Test
  void update_WhenStudentNotFound_ShouldThrowException() {
    // Given
    UUID nonExistentId = UUID.randomUUID();
    when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> service.update(nonExistentId, studentDTO));

    assertEquals("Not found", exception.getMessage());
    verify(repository).findById(nonExistentId);
    verify(repository, never()).save(any());
  }

  @Test
  void delete_ShouldCallRepositoryDelete() {
    // Given
    doNothing().when(repository).deleteById(studentId);

    // When
    service.delete(studentId);

    // Then
    verify(repository).deleteById(studentId);
  }
}
