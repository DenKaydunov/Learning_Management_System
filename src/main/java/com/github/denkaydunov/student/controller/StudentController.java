package com.github.denkaydunov.student.controller;

import com.github.denkaydunov.student.model.StudentDto;
import com.github.denkaydunov.student.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

  private final StudentService service;

  @GetMapping
  public List<StudentDto> getAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public StudentDto getOne(@PathVariable UUID id) {
    return service.findById(id);
  }

  @PostMapping
  public StudentDto create(@Valid @RequestBody StudentDto dto) {
    return service.create(dto);
  }

  @PutMapping("/{id}")
  public StudentDto update(@PathVariable UUID id, @RequestBody StudentDto dto) {
    return service.update(id, dto);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable UUID id) {
    service.delete(id);
  }
}