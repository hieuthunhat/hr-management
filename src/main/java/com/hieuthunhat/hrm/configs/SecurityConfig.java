package com.hieuthunhat.hrm.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import com.hieuthunhat.hrm.securities.JsonAuthEntryPoint;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  SecurityFilterChain api(HttpSecurity http, JsonAuthEntryPoint jsonAuthEntryPoint, AccessDeniedHandler accessDeniedHandler) throws Exception {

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
        .httpBasic(res -> res.authenticationEntryPoint(jsonAuthEntryPoint))
        .csrf(csrf -> csrf.disable())
        .exceptionHandling(e -> e.authenticationEntryPoint(jsonAuthEntryPoint).accessDeniedHandler(accessDeniedHandler));

    return http.build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
