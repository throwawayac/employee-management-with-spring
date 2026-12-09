package com.tu.employeemanagement.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// tells Swagger UI that the API uses HTTP Basic: it shows an Authorize button, asks for the username and password
// once, and sends them with every request it makes from then on
@Configuration
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
// info is required by OpenAPI. Without @OpenAPIDefinition springdoc fills in "OpenAPI definition" by itself, but
// once the annotation is here, it only takes what the annotation says
@OpenAPIDefinition(
        info = @Info(title = "Employee Management API", version = "v1"),
        security = @SecurityRequirement(name = "basicAuth")) // for every endpoint
public class OpenApiConfig {
}
