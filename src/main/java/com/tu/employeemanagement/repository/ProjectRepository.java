package com.tu.employeemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.tu.employeemanagement.dto.ProjectReportDto;
import com.tu.employeemanagement.model.Project;

@Repository 
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByName(String name);

    @Query("""
        SELECT new com.tu.employeemanagement.dto.ProjectReportDto(p.id, p.name, COUNT(e.id))
        FROM Project p
        LEFT JOIN p.employees e ON e.isDeleted = false
        GROUP BY p.id, p.name
        ORDER BY COUNT(e) DESC, p.name
        """)
    List<ProjectReportDto> getReport();
}
