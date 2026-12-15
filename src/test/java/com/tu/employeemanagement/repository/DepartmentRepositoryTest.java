package com.tu.employeemanagement.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.tu.employeemanagement.config.JpaAuditingConfig;
import com.tu.employeemanagement.model.Department;
import com.tu.employeemanagement.model.Employee;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.within;
import java.time.temporal.ChronoUnit;

// a slice test for the database layer: Spring starts only JPA and the repositories, on an in-memory H2 database
// (it replaces the configured one on its own, so no test profile is needed). Each test runs in a transaction
// that's rolled back at the end, so the tests can't see each other's rows. Mocks can't test a query; this can
@DataJpaTest
@Import(JpaAuditingConfig.class) // the slice leaves configuration classes out; without auditing, created_at would be null
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findDepartmentsWithoutEmployeesIgnoresSoftDeletedEmployees() {
        Department finance = departmentRepository.save(Department.builder().name("Finance").build());
        Department marketing = departmentRepository.save(Department.builder().name("Marketing").build());
        departmentRepository.save(Department.builder().name("Research").build());
        employeeRepository.save(employee("john.doe@example.com", finance, false));
        employeeRepository.save(employee("jane.smith@example.com", marketing, true));

        List<Department> result = departmentRepository.findDepartmentsWithoutEmployees();

        // Finance has an active employee. Marketing's only employee is soft-deleted, so it counts as having none;
        // with the soft-delete condition in WHERE instead of ON, the query would return no departments at all
        assertThat(result).extracting(Department::getName).containsExactlyInAnyOrder("Marketing", "Research");
    }

    @Test
    void saveFillsInCreatedAtAndUpdatedAt() {
        Department research = departmentRepository.save(Department.builder().name("Research").build());

        assertThat(research.getCreatedAt()).isNotNull();
        assertThat(research.getUpdatedAt()).isEqualTo(research.getCreatedAt()); // a new row: both are the same moment
    }

    @Test
    void anUpdateChangesUpdatedAtButNotCreatedAt() {
        Department research = departmentRepository.saveAndFlush(Department.builder().name("Research").build());
        Instant createdAt = research.getCreatedAt();
        Instant firstUpdatedAt = research.getUpdatedAt();

        research.setName("Research and Development");
        departmentRepository.saveAndFlush(research); // the flush runs the UPDATE, and the auditing with it
        Department reloaded = departmentRepository.findById(research.getId()).orElseThrow();
        assertThat(reloaded.getCreatedAt()).isCloseTo(createdAt, within(1, ChronoUnit.MICROS));
        assertThat(reloaded.getCreatedAt()).isEqualTo(createdAt);
        assertThat(reloaded.getUpdatedAt()).isAfter(firstUpdatedAt);
    }

    private static Employee employee(String email, Department department, boolean deleted) {
        return Employee.builder()
                .firstName("Test")
                .lastName("Employee")
                .email(email)
                .department(department)
                .isDeleted(deleted)
                .build();
    }

}
