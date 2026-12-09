package com.tu.employeemanagement.seeder;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.tu.employeemanagement.model.AppUser;
import com.tu.employeemanagement.model.Role;
import com.tu.employeemanagement.repository.AppUserRepository;
import com.tu.employeemanagement.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@Order(4) // after EmployeeSeeder: the user account is linked to one of its employees
public class UserSeeder implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        
        if (appUserRepository.count() > 0) {
            log.info("Users already exist!");
            return;
        }

        AppUser user = AppUser.builder()
                .username("user")
                .password(passwordEncoder.encode("password"))
                .role(Role.USER)
                // Jane Smith's account, for GET /api/employees/me. admin below gets no employee: it's only an account
                .employee(employeeRepository.findByEmail("jane.smith@example.com").orElse(null))
                .build();

        AppUser admin = AppUser.builder()
                .username("admin")
                .password(passwordEncoder.encode("adminPassword"))
                .role(Role.ADMIN)
                .build();

        appUserRepository.saveAll(List.of(user, admin));
        log.info("Users seeded successfully.");
    }

}
