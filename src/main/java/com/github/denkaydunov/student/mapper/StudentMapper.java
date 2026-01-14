package com.github.denkaydunov.student.mapper;

import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.model.StudentDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StudentMapper {

  StudentDTO toDto(Student student);

  @Mapping(target = "courses", ignore = true)
  @Mapping(target = "id", ignore = true)
  Student toEntity(StudentDTO dto);

  @Mapping(target = "courses", ignore = true)
  void updateEntityFromDto(StudentDTO dto, @MappingTarget Student student);
}