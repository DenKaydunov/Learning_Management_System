package com.github.denkaydunov.student.service;

import com.github.denkaydunov.student.mapper.StudentMapper;
import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.model.StudentDTO;
import com.github.denkaydunov.student.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository repository;
    private final StudentMapper mapper;

    public List<StudentDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    public StudentDTO findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(EntityNotFoundException::new);
    }

    public StudentDTO create(StudentDTO dto) {
        Student student = mapper.toEntity(dto);
        return mapper.toDto(repository.save(student));
    }

    public StudentDTO update(UUID id, StudentDTO dto) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        mapper.updateEntityFromDto(dto, student);
        return mapper.toDto(repository.save(student));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }
}