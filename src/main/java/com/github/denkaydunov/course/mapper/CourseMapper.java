package com.github.denkaydunov.course.mapper;

import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    uses = {LessonMapper.class}
)
public interface CourseMapper {


  CourseDTO toDto(Course course);

  @Mapping(target = "id", ignore = true)
  Course toEntity(CourseDTO dto);

  void updateEntityFromDto(CourseDTO dto, @MappingTarget Course course);
}