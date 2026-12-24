package com.hieuthunhat.hrm.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  SecurityFilterChain api(HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/accounts/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/employees").hasAnyRole("ADMIN", "HR", "MANAGER")
        .requestMatchers(HttpMethod.PUT, "/api/employees/**").hasAnyRole("ADMIN", "HR")
        .requestMatchers(HttpMethod.POST, "/api/employees/**").hasAnyRole("ADMIN", "HR")
        .requestMatchers(HttpMethod.DELETE, "/api/employees/**").hasAnyRole("ADMIN", "HR")
        .requestMatchers(HttpMethod.GET, "/api/departments/**").authenticated()
        .requestMatchers(HttpMethod.PUT, "/api/departments/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/departments/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/departments/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/jobs/**").authenticated()
        .requestMatchers(HttpMethod.PUT, "/api/jobs/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/jobs/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/jobs/**").hasRole("ADMIN")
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

  // @Bean
  // UserDetailsService users() {
  //   return new InMemoryUserDetailsManager(
  //       User.withUsername("admin").password("{noop}admin123").roles("ADMIN").build(),
  //       User.withUsername("firstHR").password("{noop}hr123").roles("HR").build(),
  //       User.withUsername("firstManager").password("{noop}hr123").roles("MANAGER").build(),
  //       User.withUsername("firstEmployee").password("{noop}employee123").roles("EMPLOYEE").build());
  // }
}
