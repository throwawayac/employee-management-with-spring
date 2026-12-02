package com.tu.employeemanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tu.employeemanagement.dto.ProjectDto;
import com.tu.employeemanagement.dto.ProjectReportDto;
import com.tu.employeemanagement.exception.ConflictException;
import com.tu.employeemanagement.exception.ResourceNotFoundException;
import com.tu.employeemanagement.mapper.ProjectMapper;
import com.tu.employeemanagement.model.Employee;
import com.tu.employeemanagement.model.Project;
import com.tu.employeemanagement.repository.ProjectRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@Transactional 
@RequiredArgsConstructor 
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final EmployeeService employeeService;

    public List<ProjectDto> getAll() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toDto)
                .toList();
    }

    public ProjectDto getById(Long id) {
        return projectRepository.findById(id)
                .map(projectMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    public List<ProjectReportDto> getReport() {
        return projectRepository.getReport();
    }

    public ProjectDto create(ProjectDto dto) {
        if (projectRepository.existsByName(dto.getName())) {
            throw new ConflictException("Project with name '" + dto.getName() + "' already exists.");
        }
        Project project = projectMapper.toEntity(dto);
        project.setId(null); // Ensure the ID is null for a new entity
        return projectMapper.toDto(projectRepository.save(project));
    }

    public ProjectDto addEmployee(Long projectId, Long employeeId) {
        Project project = findProject(projectId);

        Employee employee = employeeService.findEmployee(employeeId);

        project.getEmployees().add(employee);
        return projectMapper.toDto(projectRepository.save(project));
    }

    public ProjectDto removeEmployee(Long projectId, Long employeeId) {
        Project project = findProject(projectId);

        project.getEmployees().removeIf(employee -> employee.getId().equals(employeeId));
        return projectMapper.toDto(projectRepository.save(project));
    }

    // hard delete only TODO: consider implementing soft delete for projects as well 
    public void delete(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }
}
