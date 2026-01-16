package com.github.denkaydunov.course.controller;

import com.github.denkaydunov.course.model.LessonDTO;
import com.github.denkaydunov.course.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService service;

    @GetMapping
    public List<LessonDTO> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LessonDTO getById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    public LessonDTO create(@Valid @RequestBody LessonDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public LessonDTO update(@PathVariable UUID id, @Valid @RequestBody LessonDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
