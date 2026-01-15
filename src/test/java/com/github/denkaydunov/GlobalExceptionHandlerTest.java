package com.github.denkaydunov;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.denkaydunov.course.controller.CourseController;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.service.CourseService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {CourseController.class})
class GlobalExceptionHandlerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private CourseService courseService;

  @Test
  void handleValidationException_ShouldReturnBadRequestWithErrors() throws Exception {
    // Given
    CourseDTO invalidDTO = CourseDTO.builder()
        .title("") // Invalid: blank title
        .price(new BigDecimal("-10")) // Invalid: negative price
        .build();

    // When & Then
    mockMvc.perform(post("/api/courses")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidDTO)))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Bad Request"))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
        .andExpect(jsonPath("$.errors").exists())
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void handleEntityNotFoundException_ShouldReturnNotFound() throws Exception {
    // Given
    UUID nonExistentId = UUID.randomUUID();
    when(courseService.update(any(UUID.class), any(CourseDTO.class)))
        .thenThrow(new EntityNotFoundException("Course not found"));

    CourseDTO updateDTO = CourseDTO.builder()
        .title("Updated Course")
        .price(new BigDecimal("100.00"))
        .build();

    // When & Then
    mockMvc.perform(put("/api/courses/{id}", nonExistentId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateDTO)))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Entity Not Found"))
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").value("Course not found"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void handleGlobalException_ShouldReturnInternalServerError() throws Exception {
    // Given
    UUID courseId = UUID.randomUUID();
    when(courseService.update(any(UUID.class), any(CourseDTO.class)))
        .thenThrow(new RuntimeException("Unexpected error"));

    CourseDTO updateDTO = CourseDTO.builder()
        .title("Updated Course")
        .price(new BigDecimal("100.00"))
        .build();

    // When & Then
    mockMvc.perform(put("/api/courses/{id}", courseId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateDTO)))
        .andExpect(status().isInternalServerError())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Server Error"))
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.detail").value("An unexpected error occurred"))
        .andExpect(jsonPath("$.rawMessage").value("Unexpected error"))
        .andExpect(jsonPath("$.timestamp").exists());
  }
}
