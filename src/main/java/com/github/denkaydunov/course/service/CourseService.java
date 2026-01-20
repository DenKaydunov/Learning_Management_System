package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.mapper.CourseMapper;
import com.github.denkaydunov.course.mapper.LessonMapper;
import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.model.Lesson;
import com.github.denkaydunov.course.model.LessonDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

  private final CourseRepository courseRepository;
  private final CourseMapper courseMapper;
  private final LessonMapper lessonMapper;

  public List<CourseDTO> findAll() {
    return courseRepository.findAll().stream().map(courseMapper::toDto).toList();
  }

  public CourseDTO findCourseDtoById(UUID id) {
    return courseRepository.findById(id)
        .map(courseMapper::toDto)
        .orElseThrow(EntityNotFoundException::new);
  }

  public Course findCourseById(UUID id) {
    return courseRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));
  }

  public CourseDTO create(CourseDTO dto) {
    Course course = courseMapper.toEntity(dto);
    return courseMapper.toDto(courseRepository.save(course));
  }

  public CourseDTO update(UUID id, CourseDTO dto) {
    Course course = findCourseById(id);
    courseMapper.updateEntityFromDto(dto, course);
    return courseMapper.toDto(courseRepository.save(course));
  }

  public void delete(UUID id) {
    courseRepository.deleteById(id);
  }

  /**
   * Adds a new lesson to an existing course. * @param id The UUID of the course.
   *
   * @param lessonDto Data for the new lesson.
   * @return The updated CourseDTO containing the new lesson.
   */
  @Transactional
  public CourseDTO addLesson(UUID id, @Valid LessonDTO lessonDto) {
    Course course = findCourseById(id);
    Lesson lesson = lessonMapper.toEntity(lessonDto);
    lesson.setCourse(course);
    course.getLessons().add(lesson);
    courseRepository.save(course);
    return courseMapper.toDto(course);
  }
}