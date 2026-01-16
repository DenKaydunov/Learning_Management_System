package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.mapper.CourseMapper;
import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CourseJobService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;
    private final EmailService emailService;

    @Scheduled(cron = "0 32 23 * * *")
    public List<CourseDTO> collectCoursesStartingTomorrow() {
        // Вычисляем начало и конец завтрашнего дня
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDateTime startOfDay = tomorrow.atStartOfDay();
        LocalDateTime endOfDay = tomorrow.atTime(LocalTime.MAX);

        log.info("Starting job to collect courses for: {}", tomorrow);

        List<Course> startingTomorrow = courseRepository.findAllByStartDateBetween(startOfDay, endOfDay);

        if (startingTomorrow.isEmpty()) {
            log.info("No courses starting tomorrow.");
        } else {
            log.info("Found {} courses starting tomorrow:", startingTomorrow.size());
            startingTomorrow.forEach(c -> log.info("Course ID: {}, Title: {}", c.getId(), c.getTitle()));
        }
        return startingTomorrow.stream()
            .map(courseMapper::toDto)
            .toList();
    }

  @Scheduled(cron = "0 32 23 * * *")
  @Transactional(readOnly = true)
  public void collectAndNotify() {
    LocalDate tomorrow = LocalDate.now().plusDays(1);
    List<Course> courses = courseRepository.findAllByStartDateBetween(
        tomorrow.atStartOfDay(),
        tomorrow.atTime(LocalTime.MAX)
    );

    for (Course course : courses) {
      course.getStudents().forEach(student ->
          emailService.sendEmail(student.getEmail(), course.getTitle())
      );
    }
  }
}