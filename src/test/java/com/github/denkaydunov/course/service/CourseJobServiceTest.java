package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.repository.CourseRepository;
import com.github.denkaydunov.student.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseJobServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private CourseJobService courseJobService;

    @Test
    @DisplayName("Должен находить курсы на завтра и вызывать отправку email для каждого студента")
    void shouldCollectCoursesAndSendEmails() {
        // GIVEN: Готовим данные
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDateTime start = tomorrow.atStartOfDay();

        // Создаем студента
        Student student = new Student();
        student.setEmail("test@student.com");

        // Создаем курс
        Course course = new Course();
        course.setId(UUID.randomUUID());
        course.setTitle("Java Unit Testing");
        course.setStudents(Set.of(student));

        when(courseRepository.findAllByStartDateBetween(eq(start), any(LocalDateTime.class)))
                .thenReturn(List.of(course));

        // WHEN: Запускаем метод
        courseJobService.collectAndNotify();

        // THEN: Проверяем результат
        // 1. Проверяем, что репозиторий вызывался с правильными датами
        verify(courseRepository, times(1)).findAllByStartDateBetween(eq(start), any(LocalDateTime.class));
        
        // 2. Проверяем, что emailService был вызван для студента
        verify(emailService, times(1)).sendEmail("test@student.com", "Java Unit Testing");
    }
}