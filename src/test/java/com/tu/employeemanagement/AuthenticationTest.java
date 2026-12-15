package com.tu.employeemanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.tu.employeemanagement.repository.AppUserRepository;

// the whole application on H2, like EmployeeManagementApplicationTests, and MockMvc sends a real
// Authorization: Basic header. So a login goes all the way through: AppUserDetailsService, the users table that
// UserSeeder filled, and BCrypt
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void theSeededAdminCanLogIn() throws Exception {
        mockMvc.perform(get("/api/departments").with(httpBasic("admin", "adminPassword")))
                .andExpect(status().isOk());
    }

    @Test
    void aWrongPasswordGets401() throws Exception {
        mockMvc.perform(get("/api/departments").with(httpBasic("admin", "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Log in with a valid username and password"));
    }

    @Test
    void passwordsAreStoredAsBCryptHashes() {
        String hash = appUserRepository.findByUsername("admin").orElseThrow().getPassword();

        // $2a$ is the BCrypt version, 10 the cost: 2^10 rounds. Then come the salt and the hash itself
        assertThat(hash).isNotEqualTo("adminPassword").startsWith("$2a$10$").hasSize(60);
        assertThat(passwordEncoder.matches("adminPassword", hash)).isTrue();
        assertThat(passwordEncoder.encode("adminPassword")).isNotEqualTo(hash); // a new random salt, so a different hash
    }

    // GET /api/employees/me all the way through: the employee_id column from V5, AppUser.employee, and the link
    // UserSeeder makes between the user account and Jane Smith
    @Test
    void theSeededUserGetsTheirOwnEmployee() throws Exception {
        mockMvc.perform(get("/api/employees/me").with(httpBasic("user", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jane.smith@example.com"));
    }

    @Test
    void anAccountWithoutAnEmployeeGets404() throws Exception {
        mockMvc.perform(get("/api/employees/me").with(httpBasic("admin", "adminPassword")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No employee found for user 'admin'"));
    }

    @Test
    void anUnknownUsernameGetsTheSame401AsAWrongPassword() throws Exception {
        mockMvc.perform(get("/api/departments").with(httpBasic("nobody", "adminPassword")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Log in with a valid username and password"));
    }

}
