package com.github.denkaydunov.course.mapper;

import com.github.denkaydunov.course.model.Course;
import com.github.denkaydunov.course.model.CourseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {
    CourseDTO toDto(Course course);
    Course toEntity(CourseDTO dto);
    
    void updateEntityFromDto(CourseDTO dto, @MappingTarget Course course);
}