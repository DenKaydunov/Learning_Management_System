package com.github.denkaydunov.student.mapper;

import com.github.denkaydunov.student.model.Student;
import com.github.denkaydunov.student.model.StudentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StudentMapper {

  StudentDto toDto(Student student);

  @Mapping(target = "courses", ignore = true)
  @Mapping(target = "id", ignore = true)
  Student toEntity(StudentDto dto);

  @Mapping(target = "courses", ignore = true)
  void updateEntityFromDto(StudentDto dto, @MappingTarget Student student);
}