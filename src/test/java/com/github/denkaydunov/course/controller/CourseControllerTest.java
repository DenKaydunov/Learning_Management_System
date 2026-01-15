package com.github.denkaydunov.course.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CourseService service;

    private CourseDTO courseDTO;
    private UUID courseId;

    @BeforeEach
    void setUp() {
        courseId = UUID.randomUUID();
        courseDTO = CourseDTO.builder()
                .id(courseId)
                .title("Java Basics")
                .description("Introduction to Java")
                .price(new BigDecimal("99.99"))
                .coinsPaid(new BigDecimal("50.00"))
                .build();
    }

    @Test
    void getAll_ShouldReturnListOfCourses() throws Exception {
        // Given
        List<CourseDTO> courses = List.of(courseDTO);
        when(service.findAll()).thenReturn(courses);

        // When & Then
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(courseId.toString()))
                .andExpect(jsonPath("$[0].title").value("Java Basics"))
                .andExpect(jsonPath("$[0].description").value("Introduction to Java"))
                .andExpect(jsonPath("$[0].price").value(99.99))
                .andExpect(jsonPath("$[0].coinsPaid").value(50.00));

        verify(service).findAll();
    }

    @Test
    void getAll_WhenNoCourses_ShouldReturnEmptyList() throws Exception {
        // Given
        when(service.findAll()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll();
    }

    @Test
    void create_WithValidData_ShouldReturnCreatedCourse() throws Exception {
        // Given
        CourseDTO inputDTO = CourseDTO.builder()
                .title("New Course")
                .description("New Description")
                .price(new BigDecimal("149.99"))
                .build();

        CourseDTO createdDTO = CourseDTO.builder()
                .id(courseId)
                .title("New Course")
                .description("New Description")
                .price(new BigDecimal("149.99"))
                .build();

        when(service.create(any(CourseDTO.class))).thenReturn(createdDTO);

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(courseId.toString()))
                .andExpect(jsonPath("$.title").value("New Course"))
                .andExpect(jsonPath("$.description").value("New Description"))
                .andExpect(jsonPath("$.price").value(149.99));

        verify(service).create(any(CourseDTO.class));
    }

    @Test
    void create_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        CourseDTO invalidDTO = CourseDTO.builder()
                .title("") // Invalid: blank title
                .price(new BigDecimal("-10")) // Invalid: negative price
                .build();

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    void update_WithValidData_ShouldReturnUpdatedCourse() throws Exception {
        // Given
        CourseDTO updateDTO = CourseDTO.builder()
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

        when(service.update(eq(courseId), any(CourseDTO.class))).thenReturn(updatedDTO);

        // When & Then
        mockMvc.perform(put("/api/courses/{id}", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(courseId.toString()))
                .andExpect(jsonPath("$.title").value("Updated Course"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.price").value(199.99));

        verify(service).update(eq(courseId), any(CourseDTO.class));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(service).delete(courseId);

        // When & Then
        mockMvc.perform(delete("/api/courses/{id}", courseId))
                .andExpect(status().isOk());

        verify(service).delete(courseId);
    }
}
