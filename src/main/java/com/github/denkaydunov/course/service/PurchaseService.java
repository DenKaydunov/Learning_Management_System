package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.service.StudentService;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseService {

  private final CourseService courseService;
  private final StudentService studentService;

  @Transactional
  public void buyCourse(UUID courseId, UUID studentId) {
    Student student = studentService.findByIdWithLock(studentId);
    Course course = courseService.findCourseById(courseId);
    studentService.validateNotEnrolled(student, course);
    BigDecimal price = course.getPrice();
    studentService.validateCoinsEnough(student, price);

    student.setCoins(student.getCoins().subtract(price));
    student.getCourses().add(course);
    course.getStudents().add(student);

    studentService.save(student);
    log.info("Student {} successfully bought course {} for {} coins",
        studentId, course.getTitle(), price);
  }
}