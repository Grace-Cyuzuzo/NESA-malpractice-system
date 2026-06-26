package com.nesa.malpractice.config;

import com.nesa.malpractice.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the NESA Malpractice Reporting System.
 * Enforces role-based access control so each user only accesses
 * the features they are authorised to use.
 *
 * Role hierarchy:
 *   ROLE_INVIGILATOR      — Submit reports only
 *   ROLE_HEAD_TEACHER     — Submit + view reports
 *   ROLE_DISTRICT_INSPECTOR — Submit + view + validate reports
 *   ROLE_NESA_OFFICER     — View + investigate + statistics
 *   ROLE_ADMIN            — Everything including user management
 *
 * @author Grace
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Autowired
  private CustomUserDetailsService userDetailsService;

  /**
   * Password encoder using BCrypt hashing algorithm.
   *
   * @return BCryptPasswordEncoder instance
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * Configures all HTTP security rules based on the Use Case Diagram.
   * Each role can only access the pages and actions assigned to them.
   *
   * @param http the HttpSecurity configuration object
   * @return configured SecurityFilterChain
   * @throws Exception if configuration fails
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http)
      throws Exception {

    http
        // CSRF disabled — prototype application
        .csrf(csrf -> csrf.disable())

        .authorizeHttpRequests(auth -> auth

            // ── Public — no login needed ───────────────────────────
            .requestMatchers("/login", "/register", "/css/**", "/js/**", "/")
            .permitAll()

            // ── Admin ONLY: manage user accounts ──────────────────
            .requestMatchers("/admin/**")
            .hasAuthority("ROLE_ADMIN")

            // ── NESA Officer + Admin: investigate, sanction, stats ─
            .requestMatchers(
                "/reports/*/update-status",
                "/reports/*/sanction",
                "/statistics")
            .hasAnyAuthority("ROLE_NESA_OFFICER", "ROLE_ADMIN")

            // ── Officer + Admin + Inspector + Head Teacher: view reports ─
            // Invigilator can only submit, not browse all reports
            .requestMatchers("/reports", "/reports/*")
            .hasAnyAuthority(
                "ROLE_NESA_OFFICER",
                "ROLE_ADMIN",
                "ROLE_DISTRICT_INSPECTOR",
                "ROLE_HEAD_TEACHER")

            // ── Submit report — all roles except admin ─────────────
            .requestMatchers("/reports/new")
            .hasAnyAuthority(
                "ROLE_INVIGILATOR",
                "ROLE_HEAD_TEACHER",
                "ROLE_DISTRICT_INSPECTOR",
                "ROLE_NESA_OFFICER")

            // ── All other pages — any logged-in user ───────────────
            .anyRequest().authenticated()
        )

        // ── Login ──────────────────────────────────────────────────
        .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .defaultSuccessUrl("/dashboard", true)
            .failureUrl("/login?error=true")
            .permitAll()
        )

        // ── Logout ─────────────────────────────────────────────────
        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout=true")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .permitAll()
        )

        // ── Access denied: redirect to friendly page ───────────────
        .exceptionHandling(ex -> ex
            .accessDeniedPage("/access-denied")
        );

    return http.build();
  }

  /**
   * Configures authentication using our custom UserDetailsService.
   *
   * @param http the HttpSecurity object
   * @return configured AuthenticationManager
   * @throws Exception if configuration fails
   */
  @Bean
  public AuthenticationManager authenticationManager(HttpSecurity http)
      throws Exception {
    AuthenticationManagerBuilder builder =
        http.getSharedObject(AuthenticationManagerBuilder.class);
    builder
        .userDetailsService(userDetailsService)
        .passwordEncoder(passwordEncoder());
    return builder.build();
  }
}
