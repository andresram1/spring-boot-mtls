package com.example.springbootmtls.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

// java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .x509(x -> x.subjectPrincipalRegex("CN=(.*?)(?:,|$)"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    // Example: map known CNs to roles. Replace with your own user source.
    @Bean
    UserDetailsService userDetailsService() {
        UserDetails client = User.withUsername("client-app-1")
                .password("{noop}N/A")
                .roles("APP_CLIENT")
                .build();
        return new InMemoryUserDetailsManager(client);
    }
}