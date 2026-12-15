package com.tu.employeemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.tu.employeemanagement.repository.EmployeeRepository;

import org.springframework.transaction.annotation.Transactional;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@AutoConfigureMockMvc
class PostgresIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void theEmployeeListWorksOnPostgres() throws Exception {
        mockMvc.perform(get("/api/employees").with(httpBasic("user", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(4));
    }

    @Test
    @Transactional
    void aSoftDeletedEmployeeIsGoneFromMe() throws Exception {
        Long janeId = employeeRepository.findByEmail("jane.smith@example.com").orElseThrow().getId();

        mockMvc.perform(delete("/api/employees/{id}", janeId).with(httpBasic("admin", "adminPassword")))
                .andExpect(status().isNoContent());
        
        mockMvc.perform(get("/api/employees/me").with(httpBasic("user", "password")))
                .andExpect(status().isNotFound());
    }

}
