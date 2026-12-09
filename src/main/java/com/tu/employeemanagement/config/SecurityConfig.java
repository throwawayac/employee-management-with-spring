package com.tu.employeemanagement.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfig {

    // every request passes through Spring Security's filters before it reaches a controller. This bean sets them up:
    // how a request logs in, which requests need which role, and what the answer is when they don't have it
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception {
        // the filters turn requests away before Spring MVC sees them, so GlobalExceptionHandler doesn't hear about it.
        // handlerExceptionResolver is the part of Spring MVC that calls the @ExceptionHandler methods: handing it the
        // exception gives 401 and 403 the same ProblemDetail body as every other error. Unlike Spring's own 401, this
        // one has no WWW-Authenticate header, so a browser never opens its login dialog or remembers a password
        AuthenticationEntryPoint unauthorized =
                (request, response, exception) -> exceptionResolver.resolveException(request, response, null, exception);
        AccessDeniedHandler forbidden =
                (request, response, exception) -> exceptionResolver.resolveException(request, response, null, exception);

        http
                // CSRF protection guards against other websites using what a browser sends on its own: a session
                // cookie, or a password it remembered. This API has neither: no session, and no login dialog (see above)
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // log in with the header Authorization: Basic base64(username:password).
                // 401: no username and password, or wrong ones
                .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))
                // 403: logged in, but the role isn't allowed
                .exceptionHandling(exceptions -> exceptions.accessDeniedHandler(forbidden))
                // checked from top to bottom: the first rule that matches the request decides
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // a request that fails with an exception nobody handles is forwarded to /error, which builds
                        // the 500 response. The forward passes through these rules again, so /error has to be open
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("USER", "ADMIN") // reading
                        .anyRequest().hasRole("ADMIN")); // everything else: creating, changing, deleting
        return http.build();
    }

    // turns a password into a BCrypt hash (UserSeeder) and checks a password against a hash (every login).
    // BCrypt adds a random salt, so the same password gives a different hash every time, and it's slow on purpose,
    // so someone who steals the users table can only try a few guesses per second for each hash
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
