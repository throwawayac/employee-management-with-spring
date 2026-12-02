package com.tu.employeemanagement.dto;

import java.time.Instant;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor 
@AllArgsConstructor 
@Getter 
@Setter 
public class ProjectDto {

    private Long id;

    @NotBlank(message = "Project name is required")
    @Size(min = 2, max = 50, message = "Project name must be between 2 and 50 characters")
    private String name;

    private Instant createdAt;
    private Instant updatedAt;

    private Set<EmployeeDto> employees;

}
