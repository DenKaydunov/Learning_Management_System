package com.github.denkaydunov.course.model;

import com.github.denkaydunov.student.model.StudentDto;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {

  private UUID id;

  @NotBlank(message = "Title is mandatory")
  @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
  private String title;

  @Size(max = 1000, message = "Description is too long (max 1000 chars)")
  private String description;

  @NotNull(message = "Price is mandatory")
  @PositiveOrZero(message = "Price cannot be negative")
  @Digits(integer = 8, fraction = 2, message = "Price format is invalid")
  private BigDecimal price;

  @PositiveOrZero(message = "Coins paid cannot be negative")
  private BigDecimal coinsPaid;

  private Set<LessonDTO> lessons;

  private Set<StudentDto> students;
}