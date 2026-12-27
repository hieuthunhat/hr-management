package com.hieuthunhat.hrm.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
<<<<<<< HEAD
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
=======
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
>>>>>>> e2f324d (wip)
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
<<<<<<< HEAD
=======
@EnableMethodSecurity
>>>>>>> e2f324d (wip)
public class SecurityConfig {

  @Bean
  SecurityFilterChain api(HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/accounts/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/employees").hasAnyRole("ADMIN", "HR", "MANAGER")
<<<<<<< HEAD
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
=======
        .requestMatchers(HttpMethod.GET, "/api/employees/*").authenticated()
        .requestMatchers("/api/employees/**").hasAnyRole("ADMIN", "HR")
        .requestMatchers(HttpMethod.GET, "/api/departments/**").authenticated()
        .requestMatchers("/api/departments/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/api/jobs/**").authenticated()
        .requestMatchers("/api/jobs/**").hasRole("ADMIN")
>>>>>>> e2f324d (wip)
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
<<<<<<< HEAD

  // @Bean
  // UserDetailsService users() {
  //   return new InMemoryUserDetailsManager(
  //       User.withUsername("admin").password("{noop}admin123").roles("ADMIN").build(),
  //       User.withUsername("firstHR").password("{noop}hr123").roles("HR").build(),
  //       User.withUsername("firstManager").password("{noop}hr123").roles("MANAGER").build(),
  //       User.withUsername("firstEmployee").password("{noop}employee123").roles("EMPLOYEE").build());
  // }
=======
>>>>>>> e2f324d (wip)
}
