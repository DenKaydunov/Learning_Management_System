package com.github.denkaydunov.student.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.denkaydunov.LearningManagementSystemApplication;
import com.github.denkaydunov.student.model.StudentDto;
import com.github.denkaydunov.student.repository.StudentRepository;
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
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = LearningManagementSystemApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    private StudentDto studentDTO;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        studentDTO = StudentDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .coins(new BigDecimal("100.00"))
                .build();
    }

    @Test
    void createStudent_ShouldPersistAndReturnStudent() throws Exception {
        // When
        String response = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.coins").value(100.00))
                .andReturn()
                .getResponse()
                .getContentAsString();

        StudentDto createdStudent = objectMapper.readValue(response, StudentDto.class);

        // Then
        assertNotNull(createdStudent.getId());
        assertTrue(studentRepository.existsById(createdStudent.getId()));
        assertEquals(1, studentRepository.count());
    }

    @Test
    void getAllStudents_ShouldReturnAllStudents() throws Exception {
        // Given
        StudentDto student1 = StudentDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .coins(new BigDecimal("100.00"))
                .build();

        StudentDto student2 = StudentDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .dateOfBirth(LocalDate.of(1995, 5, 15))
                .coins(new BigDecimal("200.00"))
                .build();

        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1)));

        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student2)));

        // When & Then
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateStudent_ShouldUpdateExistingStudent() throws Exception {
        // Given - Create a student
        String createResponse = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        StudentDto createdStudent = objectMapper.readValue(createResponse, StudentDto.class);
        UUID studentId = createdStudent.getId();

        // When - Update the student
        StudentDto updateDTO = StudentDto.builder()
                .firstName("Updated")
                .lastName("Name")
                .email("updated@example.com")
                .dateOfBirth(LocalDate.of(1992, 3, 20))
                .coins(new BigDecimal("150.00"))
                .build();

        mockMvc.perform(put("/api/v1/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.lastName").value("Name"))
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.coins").value(150.00));

        // Then - Verify in database
        var updatedStudent = studentRepository.findById(studentId).orElseThrow();
        assertEquals("Updated", updatedStudent.getFirstName());
        assertEquals("Name", updatedStudent.getLastName());
        assertEquals("updated@example.com", updatedStudent.getEmail());
        assertEquals(new BigDecimal("150.00"), updatedStudent.getCoins());
    }

    @Test
    void updateStudent_WhenStudentNotFound_ShouldReturnError() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        StudentDto updateDTO = StudentDto.builder()
                .firstName("Updated")
                .lastName("Name")
                .email("updated@example.com")
                .dateOfBirth(LocalDate.of(1992, 3, 20))
                .coins(new BigDecimal("150.00"))
                .build();

        // When & Then
        mockMvc.perform(put("/api/v1/students/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void deleteStudent_ShouldRemoveStudentFromDatabase() throws Exception {
        // Given - Create a student
        String createResponse = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        StudentDto createdStudent = objectMapper.readValue(createResponse, StudentDto.class);
        UUID studentId = createdStudent.getId();
        assertEquals(1, studentRepository.count());

        // When
        mockMvc.perform(delete("/api/v1/students/{id}", studentId))
                .andExpect(status().isOk());

        // Then
        assertEquals(0, studentRepository.count());
        assertFalse(studentRepository.existsById(studentId));
    }

    @Test
    void createStudent_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        StudentDto invalidDTO = StudentDto.builder()
                .firstName("") // Invalid: blank first name
                .lastName("") // Invalid: blank last name
                .email("invalid-email") // Invalid: not a valid email
                .dateOfBirth(LocalDate.now().plusDays(1)) // Invalid: future date
                .coins(new BigDecimal("-10")) // Invalid: negative coins
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        assertEquals(0, studentRepository.count());
    }
}
