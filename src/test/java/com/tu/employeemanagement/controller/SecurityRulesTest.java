package com.tu.employeemanagement.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.tu.employeemanagement.config.SecurityConfig;
import com.tu.employeemanagement.service.DepartmentService;

// checks the rules in SecurityConfig on one controller: who may read, who may change, and the 401 and 403 bodies.
// @WithMockUser puts a logged-in user with the given role into the request, so no password or database is needed
@WebMvcTest(DepartmentController.class)
@Import(SecurityConfig.class)
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    void aRequestWithoutLoginGets401AsProblemDetail() throws Exception {
        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Log in with a valid username and password"));

        verifyNoInteractions(departmentService); // turned away before the controller
    }

    @Test
    @WithMockUser(roles = "USER")
    void aUserCanRead() throws Exception {
        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void aUserCannotCreateAndGets403AsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Research" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("You don't have permission to do this"));

        verifyNoInteractions(departmentService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void anAdminCanCreate() throws Exception {
        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Research" }
                                """))
                .andExpect(status().isCreated());
    }

}
