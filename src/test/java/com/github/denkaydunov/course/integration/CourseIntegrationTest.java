package com.github.denkaydunov.course.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.denkaydunov.LearningManagementSystemApplication;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = LearningManagementSystemApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CourseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    private CourseDTO courseDTO;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
        courseDTO = CourseDTO.builder()
                .title("Java Basics")
                .description("Introduction to Java programming")
                .price(new BigDecimal("99.99"))
                .coinsPaid(new BigDecimal("50.00"))
                .build();
    }

    @Test
    void createCourse_ShouldPersistAndReturnCourse() throws Exception {
        // When
        String response = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Java Basics"))
                .andExpect(jsonPath("$.description").value("Introduction to Java programming"))
                .andExpect(jsonPath("$.price").value(99.99))
                .andReturn()
                .getResponse()
                .getContentAsString();

        CourseDTO createdCourse = objectMapper.readValue(response, CourseDTO.class);

        // Then
        assertNotNull(createdCourse.getId());
        assertTrue(courseRepository.existsById(createdCourse.getId()));
        assertEquals(1, courseRepository.count());
    }

    @Test
    void getAllCourses_ShouldReturnAllCourses() throws Exception {
        // Given
        CourseDTO course1 = CourseDTO.builder()
                .title("Course 1")
                .price(new BigDecimal("100.00"))
                .build();
        CourseDTO course2 = CourseDTO.builder()
                .title("Course 2")
                .price(new BigDecimal("200.00"))
                .build();

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(course1)));

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(course2)));

        // When & Then
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateCourse_ShouldUpdateExistingCourse() throws Exception {
        // Given - Create a course
        String createResponse = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CourseDTO createdCourse = objectMapper.readValue(createResponse, CourseDTO.class);
        UUID courseId = createdCourse.getId();

        // When - Update the course
        CourseDTO updateDTO = CourseDTO.builder()
                .title("Updated Java Basics")
                .description("Updated description")
                .price(new BigDecimal("149.99"))
                .build();

        mockMvc.perform(put("/api/courses/{id}", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Java Basics"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.price").value(149.99));

        // Then - Verify in database
        var updatedCourse = courseRepository.findById(courseId).orElseThrow();
        assertEquals("Updated Java Basics", updatedCourse.getTitle());
        assertEquals("Updated description", updatedCourse.getDescription());
        assertEquals(new BigDecimal("149.99"), updatedCourse.getPrice());
    }

    @Test
    void updateCourse_WhenCourseNotFound_ShouldReturnError() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        CourseDTO updateDTO = CourseDTO.builder()
                .title("Updated Course")
                .price(new BigDecimal("100.00"))
                .build();

        // When & Then
        mockMvc.perform(put("/api/courses/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void deleteCourse_ShouldRemoveCourseFromDatabase() throws Exception {
        // Given - Create a course
        String createResponse = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(courseDTO)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CourseDTO createdCourse = objectMapper.readValue(createResponse, CourseDTO.class);
        UUID courseId = createdCourse.getId();
        assertEquals(1, courseRepository.count());

        // When
        mockMvc.perform(delete("/api/courses/{id}", courseId))
                .andExpect(status().isOk());

        // Then
        assertEquals(0, courseRepository.count());
        assertFalse(courseRepository.existsById(courseId));
    }

    @Test
    void createCourse_WithInvalidData_ShouldReturnBadRequest() throws Exception {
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

        assertEquals(0, courseRepository.count());
    }
}
