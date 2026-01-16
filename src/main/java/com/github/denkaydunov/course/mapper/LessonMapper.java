package com.github.denkaydunov.course.mapper;

import com.github.denkaydunov.course.model.CourseDTO;
import com.github.denkaydunov.course.model.Lesson;
import com.github.denkaydunov.course.model.LessonDTO;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

  @Mapping(source = "course.id", target = "courseId")
  LessonDTO toDto(Lesson lesson);

  @AfterMapping
  default void setCourseIdInLessons(@MappingTarget CourseDTO courseDto) {
    if (courseDto.getLessons() != null) {
      courseDto.getLessons().forEach(lesson ->
          lesson.setCourseId(courseDto.getId())
      );
    }
  }

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "course", ignore = true)
  Lesson toEntity(LessonDTO dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "course", ignore = true)
  void updateEntityFromDto(LessonDTO dto, @MappingTarget Lesson lesson);
}
