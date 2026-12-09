package com.tu.employeemanagement.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.tu.employeemanagement.model.AppUser;
import com.tu.employeemanagement.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = appUserRepository.findByUsername(username)
            // Spring answers it with the same 401 as a wrong password, and first runs a BCrypt check anyway, so neither
            // the response nor how long it takes reveals which usernames exist
            .orElseThrow(() -> new UsernameNotFoundException(username));

        return User.withUsername(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole().name()) // ADMIN -> ROLE_ADMIN
            .build();
    }

}
