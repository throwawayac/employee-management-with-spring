package com.tu.employeemanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA auditing for the employee management application.
 */
@Configuration
@EnableJpaAuditing 
public class JpaAuditingConfig {

}
