package com.github.denkaydunov.course.service;

import com.github.denkaydunov.course.mapper.CourseMapper;
import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.repository.CourseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository repository;
    private final CourseMapper mapper;

    public List<CourseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public CourseDTO findById(UUID id) {
      return repository.findById(id)
              .map(mapper::toDto)
              .orElseThrow(EntityNotFoundException::new);
    }

    public CourseDTO create(CourseDTO dto) {
        Course course = mapper.toEntity(dto);
        return mapper.toDto(repository.save(course));
    }

    public CourseDTO update(UUID id, CourseDTO dto) {
        Course course = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        mapper.updateEntityFromDto(dto, course);
        return mapper.toDto(repository.save(course));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }
}