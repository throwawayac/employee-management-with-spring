package com.tu.employeemanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tu.employeemanagement.dto.ProjectDto;
import com.tu.employeemanagement.dto.ProjectReportDto;
import com.tu.employeemanagement.service.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/projects")
@RequiredArgsConstructor 
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping 
    public List<ProjectDto> getAll() {
        return projectService.getAll();
    }

    @GetMapping("/{id}")
    public ProjectDto getById(@PathVariable Long id) {
        return projectService.getById(id);
    }

    @GetMapping("/report")
    public List<ProjectReportDto> getReport() {
        return projectService.getReport();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDto create(@Valid @RequestBody ProjectDto dto) {
        return projectService.create(dto);
    }

    @PutMapping("/{projectId}/add-employee/{employeeId}")
    public ProjectDto addEmployee(@PathVariable Long projectId, @PathVariable Long employeeId) {
        return projectService.addEmployee(projectId, employeeId);
    }

    @DeleteMapping("/{projectId}/add-employee/{employeeId}")
    public ProjectDto removeEmployee(@PathVariable Long projectId, @PathVariable Long employeeId) {
        return projectService.removeEmployee(projectId, employeeId);
    }
    
    // TODO: Hard delete only, implement soft delete for projects if needed
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }
}
