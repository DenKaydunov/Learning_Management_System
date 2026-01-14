package com.github.denkaydunov.course.controller;

import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService service;

    @GetMapping
    public List<CourseDTO> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CourseDTO getOne(@PathVariable UUID id) {
      return service.findById(id);
    }

    @PostMapping
    public CourseDTO create(@Valid @RequestBody CourseDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public CourseDTO update(@PathVariable UUID id, @RequestBody CourseDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}