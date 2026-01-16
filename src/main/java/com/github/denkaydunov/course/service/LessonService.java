package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.mapper.LessonMapper;
import com.github.denkaydunov.course.model.Lesson;
import com.github.denkaydunov.course.model.LessonDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import com.github.denkaydunov.course.repository.LessonRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LessonService {

  private final LessonRepository lessonRepository;
  private final CourseRepository courseRepository;
  private final LessonMapper lessonMapper;
  private final CourseService courseService;

  public List<LessonDTO> findAll() {
    return lessonRepository.findAll().stream()
        .map(lessonMapper::toDto)
        .toList();
  }

  public List<LessonDTO> findByCourseId(UUID courseId) {
    return lessonRepository.findByCourseId(courseId).stream()
        .map(lessonMapper::toDto)
        .toList();
  }

  public LessonDTO findById(UUID id) {
    Lesson lesson = findLessonById(id);
    return lessonMapper.toDto(lesson);
  }

  @Transactional
  public LessonDTO create(LessonDTO dto) {
    Lesson lesson = lessonMapper.toEntity(dto);
    if (dto.getCourseId() != null) {
      courseService.findCourseById(dto.getCourseId());
      lesson.setCourse(courseRepository.getReferenceById(dto.getCourseId()));
    }
    return lessonMapper.toDto(lessonRepository.save(lesson));
  }

  @Transactional
  public LessonDTO createForCourse(UUID courseId, LessonDTO dto) {
    courseService.findCourseById(courseId);
    Lesson lesson = lessonMapper.toEntity(dto);
    lesson.setCourse(courseRepository.getReferenceById(courseId));

    return lessonMapper.toDto(lessonRepository.save(lesson));
  }

  @Transactional
  public LessonDTO update(UUID id, LessonDTO dto) {
    Lesson lesson = findLessonById(id);
    lessonMapper.updateEntityFromDto(dto, lesson);

    if (dto.getCourseId() != null && !dto.getCourseId().equals(lesson.getCourse().getId())) {
      courseService.findCourseById(dto.getCourseId());
      lesson.setCourse(courseRepository.getReferenceById(dto.getCourseId()));
    }

    return lessonMapper.toDto(lessonRepository.save(lesson));
  }

  private Lesson findLessonById(UUID id) {
    return lessonRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));
  }

  @Transactional
  public void delete(UUID id) {
    lessonRepository.deleteById(id);
  }

}
