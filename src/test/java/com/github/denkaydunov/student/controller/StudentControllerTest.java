package com.github.denkaydunov.student.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.denkaydunov.student.model.StudentDTO;
import com.github.denkaydunov.student.service.StudentService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService service;

    private StudentDTO studentDTO;
    private UUID studentId;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        studentDTO = StudentDTO.builder()
                .id(studentId)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .coins(new BigDecimal("100.00"))
                .build();
    }

    @Test
    void getAll_ShouldReturnListOfStudents() throws Exception {
        // Given
        List<StudentDTO> students = List.of(studentDTO);
        when(service.findAll()).thenReturn(students);

        // When & Then
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(studentId.toString()))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].email").value("john.doe@example.com"))
                .andExpect(jsonPath("$[0].coins").value(100.00));

        verify(service).findAll();
    }

    @Test
    void getAll_WhenNoStudents_ShouldReturnEmptyList() throws Exception {
        // Given
        when(service.findAll()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll();
    }

    @Test
    void create_WithValidData_ShouldReturnCreatedStudent() throws Exception {
        // Given
        StudentDTO inputDTO = StudentDTO.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .dateOfBirth(LocalDate.of(1995, 5, 15))
                .coins(new BigDecimal("200.00"))
                .build();

        StudentDTO createdDTO = StudentDTO.builder()
                .id(studentId)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .dateOfBirth(LocalDate.of(1995, 5, 15))
                .coins(new BigDecimal("200.00"))
                .build();

        when(service.create(any(StudentDTO.class))).thenReturn(createdDTO);

        // When & Then
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(studentId.toString()))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.email").value("jane.smith@example.com"))
                .andExpect(jsonPath("$.coins").value(200.00));

        verify(service).create(any(StudentDTO.class));
    }

    @Test
    void create_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        StudentDTO invalidDTO = StudentDTO.builder()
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

        verify(service, never()).create(any());
    }

    @Test
    void update_WithValidData_ShouldReturnUpdatedStudent() throws Exception {
        // Given
        StudentDTO updateDTO = StudentDTO.builder()
                .firstName("Updated")
                .lastName("Name")
                .email("updated@example.com")
                .dateOfBirth(LocalDate.of(1992, 3, 20))
                .coins(new BigDecimal("150.00"))
                .build();

        StudentDTO updatedDTO = StudentDTO.builder()
                .id(studentId)
                .firstName("Updated")
                .lastName("Name")
                .email("updated@example.com")
                .dateOfBirth(LocalDate.of(1992, 3, 20))
                .coins(new BigDecimal("150.00"))
                .build();

        when(service.update(eq(studentId), any(StudentDTO.class))).thenReturn(updatedDTO);

        // When & Then
        mockMvc.perform(put("/api/v1/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(studentId.toString()))
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.lastName").value("Name"))
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.coins").value(150.00));

        verify(service).update(eq(studentId), any(StudentDTO.class));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(service).delete(studentId);

        // When & Then
        mockMvc.perform(delete("/api/v1/students/{id}", studentId))
                .andExpect(status().isOk());

        verify(service).delete(studentId);
    }
}
