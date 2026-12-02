package com.tu.employeemanagement.seeder;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.tu.employeemanagement.misc.EmployeeManagementConstants.ExceptionMessages;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.LogMessages;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.SeedProjects;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.SeederOrder;
import com.tu.employeemanagement.model.Employee;
import com.tu.employeemanagement.model.Project;
import com.tu.employeemanagement.repository.EmployeeRepository;
import com.tu.employeemanagement.repository.ProjectRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j // for cleaner logging messages to the console during seeding
@Component
@RequiredArgsConstructor
@Order(SeederOrder.PROJECTS) // runs after EmployeeSeeder so projects can be assigned employees
public class ProjectSeeder implements CommandLineRunner {

    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (projectRepository.count() > 0) {
            log.info(LogMessages.PROJECTS_ALREADY_EXIST);
            return;
        }

        List<Employee> employees = employeeRepository.findAll().stream()
                .filter(employee -> !employee.isDeleted())
                .toList();
        if (employees.isEmpty()) {
            throw new IllegalStateException(ExceptionMessages.SEED_PROJECT_EMPLOYEES_MISSING);
        }

        Project websiteRedesign = Project.builder()
                .name(SeedProjects.WEBSITE_REDESIGN)
                .employees(employeesFor(employees, 0, 1))
                .build();
        Project mobileApp = Project.builder()
                .name(SeedProjects.MOBILE_APP)
                .employees(employeesFor(employees, 1, 2))
                .build();
        Project dataMigration = Project.builder()
                .name(SeedProjects.DATA_MIGRATION)
                .employees(employeesFor(employees, 2, 3))
                .build();

        projectRepository.saveAll(List.of(websiteRedesign, mobileApp, dataMigration));
        log.info(LogMessages.PROJECTS_SEEDED);
    }

    private Set<Employee> employeesFor(List<Employee> employees, int... indexes) {
        Set<Employee> projectEmployees = new LinkedHashSet<>();
        for (int index : indexes) {
            projectEmployees.add(employees.get(index % employees.size()));
        }
        return projectEmployees;
    }

}
