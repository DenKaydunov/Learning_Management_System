package com.github.denkaydunov.course.model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonDTO {

    private UUID id;

    @NotBlank(message = "Title is mandatory")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;

    @NotNull(message = "Duration is mandatory")
    @Positive(message = "Duration must be positive")
    @Max(value = 10080, message = "Duration cannot exceed 10080 minutes (7 days)")
    private Integer duration;

    private UUID courseId;
}
