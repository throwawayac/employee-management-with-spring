package com.tu.employeemanagement.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.tu.employeemanagement.dto.ProjectDto;
import com.tu.employeemanagement.model.Project;

@Mapper(uses = EmployeeMapper.class)
public interface ProjectMapper {
    @Mapping(target = "employees", qualifiedByName = "activeEmployees")
    ProjectDto toDto(Project project);

    @Mapping(target = "employees", ignore = true) // Ignore employees when mapping from DTO to entity
    Project toEntity(ProjectDto projectDto);
}
