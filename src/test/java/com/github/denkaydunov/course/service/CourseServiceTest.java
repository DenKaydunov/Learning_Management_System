package com.github.denkaydunov.course.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.denkaydunov.course.mapper.CourseMapper;
import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import java.math.BigDecimal;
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
class CourseServiceTest {

  @Mock
  private CourseRepository repository;

  @Mock
  private CourseMapper mapper;

  @InjectMocks
  private CourseService service;

  private Course course;
  private CourseDTO courseDTO;
  private UUID courseId;

  @BeforeEach
  void setUp() {
    courseId = UUID.randomUUID();
    course = Course.builder()
        .id(courseId)
        .title("Java Basics")
        .description("Introduction to Java")
        .price(new BigDecimal("99.99"))
        .coinsPaid(new BigDecimal("50.00"))
        .build();

    courseDTO = CourseDTO.builder()
        .id(courseId)
        .title("Java Basics")
        .description("Introduction to Java")
        .price(new BigDecimal("99.99"))
        .coinsPaid(new BigDecimal("50.00"))
        .build();
  }

  @Test
  void findAll_ShouldReturnListOfCourses() {
    // Given
    List<Course> courses = List.of(course);
    when(repository.findAll()).thenReturn(courses);
    when(mapper.toDto(course)).thenReturn(courseDTO);

    // When
    List<CourseDTO> result = service.findAll();

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(courseDTO, result.getFirst());
    verify(repository).findAll();
    verify(mapper).toDto(course);
  }

  @Test
  void findAll_WhenNoCourses_ShouldReturnEmptyList() {
    // Given
    when(repository.findAll()).thenReturn(List.of());

    // When
    List<CourseDTO> result = service.findAll();

    // Then
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(repository).findAll();
    verify(mapper, never()).toDto(any());
  }

  @Test
  void create_ShouldSaveAndReturnCourse() {
    // Given
    CourseDTO inputDTO = CourseDTO.builder()
        .title("New Course")
        .description("New Description")
        .price(new BigDecimal("149.99"))
        .build();

    Course savedCourse = Course.builder()
        .id(courseId)
        .title("New Course")
        .description("New Description")
        .price(new BigDecimal("149.99"))
        .build();

    CourseDTO savedDTO = CourseDTO.builder()
        .id(courseId)
        .title("New Course")
        .description("New Description")
        .price(new BigDecimal("149.99"))
        .build();

    when(mapper.toEntity(inputDTO)).thenReturn(savedCourse);
    when(repository.save(savedCourse)).thenReturn(savedCourse);
    when(mapper.toDto(savedCourse)).thenReturn(savedDTO);

    // When
    CourseDTO result = service.create(inputDTO);

    // Then
    assertNotNull(result);
    assertEquals(savedDTO, result);
    verify(mapper).toEntity(inputDTO);
    verify(repository).save(savedCourse);
    verify(mapper).toDto(savedCourse);
  }

  @Test
  void update_WhenCourseExists_ShouldUpdateAndReturnCourse() {
    // Given
    CourseDTO updateDTO = CourseDTO.builder()
        .title("Updated Course")
        .description("Updated Description")
        .price(new BigDecimal("199.99"))
        .build();

    Course updatedCourse = Course.builder()
        .id(courseId)
        .title("Updated Course")
        .description("Updated Description")
        .price(new BigDecimal("199.99"))
        .build();

    CourseDTO updatedDTO = CourseDTO.builder()
        .id(courseId)
        .title("Updated Course")
        .description("Updated Description")
        .price(new BigDecimal("199.99"))
        .build();

    when(repository.findById(courseId)).thenReturn(Optional.of(course));
    when(repository.save(any(Course.class))).thenReturn(updatedCourse);
    when(mapper.toDto(updatedCourse)).thenReturn(updatedDTO);

    // When
    CourseDTO result = service.update(courseId, updateDTO);

    // Then
    assertNotNull(result);
    assertEquals(updatedDTO, result);
    verify(repository).findById(courseId);
    verify(mapper).updateEntityFromDto(updateDTO, course);
    verify(repository).save(course);
    verify(mapper).toDto(updatedCourse);
  }

  @Test
  void update_WhenCourseNotFound_ShouldThrowException() {
    // Given
    UUID nonExistentId = UUID.randomUUID();
    when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> service.update(nonExistentId, courseDTO));

    assertEquals("Course not found", exception.getMessage());
    verify(repository).findById(nonExistentId);
    verify(repository, never()).save(any());
  }

  @Test
  void delete_ShouldCallRepositoryDelete() {
    // Given
    doNothing().when(repository).deleteById(courseId);

    // When
    service.delete(courseId);

    // Then
    verify(repository).deleteById(courseId);
  }
}
