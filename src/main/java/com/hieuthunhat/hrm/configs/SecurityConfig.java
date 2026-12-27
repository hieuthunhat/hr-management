package com.hieuthunhat.hrm.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  SecurityFilterChain api(HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/accounts/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/employees").hasAnyRole("ADMIN", "HR", "MANAGER")
        .requestMatchers(HttpMethod.GET, "/api/employees/*").authenticated()
        .requestMatchers("/api/employees/**").hasAnyRole("ADMIN", "HR")
        .requestMatchers(HttpMethod.GET, "/api/departments/**").authenticated()
        .requestMatchers("/api/departments/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/jobs/**").authenticated()
        .requestMatchers("/api/jobs/**").hasRole("ADMIN")
        .anyRequest()
        .authenticated())
        .httpBasic(Customizer.withDefaults())
        .csrf(csrf -> csrf.disable());

    return http.build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
