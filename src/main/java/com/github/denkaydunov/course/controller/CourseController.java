package com.github.denkaydunov.course.controller;

import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.model.LessonDTO;
import com.github.denkaydunov.course.service.CourseJobService;
import com.github.denkaydunov.course.service.CourseService;
import com.github.denkaydunov.course.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

  private final CourseService courseService;
  private final CourseJobService courseJobService;
  private final PurchaseService purchaseService;

  @PostMapping("/{id}/lessons")
  @Operation(summary = "Add a new lesson to a specific course")
  public CourseDTO addLesson(
      @PathVariable UUID id,
      @Valid @RequestBody LessonDTO lessonDto) {
    return courseService.addLesson(id, lessonDto);
  }

  @GetMapping
  public List<CourseDTO> getAll() {
    return courseService.findAll();
  }

  @GetMapping("/{id}")
  public CourseDTO get(@PathVariable UUID id) {
    return courseService.findCourseDtoById(id);
  }

  @PostMapping
  public CourseDTO create(@Valid @RequestBody CourseDTO dto) {
    return courseService.create(dto);
  }

  @PutMapping("/{id}")
  public CourseDTO update(@PathVariable UUID id, @RequestBody CourseDTO dto) {
    return courseService.update(id, dto);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable UUID id) {
    courseService.delete(id);
  }

  @GetMapping("/tomorrow")
  public List<CourseDTO> collectNextCourses() {
    return courseJobService.collectCoursesStartingTomorrow();
  }

  @GetMapping("/notify")
  public void sendEmails() {
    courseJobService.collectAndNotify();
  }

  @PostMapping("/{courseId}/buy")
  @Operation(summary = "Purchase a course using coins")
  public void buyCourse(
      @PathVariable UUID courseId,
      @RequestParam UUID studentId) {
    purchaseService.buyCourse(courseId, studentId);
  }
}