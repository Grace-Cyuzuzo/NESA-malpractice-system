package com.nesa.malpractice.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.nesa.malpractice.model.User;
import com.nesa.malpractice.repository.UserRepository;

/**
 * Data initializer that creates default users when the application starts.
 * This ensures the system has users ready for testing and demonstration.
 * Runs automatically once when the application launches.
 *
 * @author [Your Name]
 * @version 1.0
 */
@Component
public class DataInitializer implements CommandLineRunner {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * Creates default users if they do not already exist in the database.
   * This method runs automatically when the application starts.
   *
   * @param args command line arguments (not used)
   */
  @Override
  public void run(String... args) {
    createUserIfNotExists(
        "Administrator", "admin",
        "admin123", "ROLE_ADMIN");

    createUserIfNotExists(
        "NESA Officer", "nesa.officer",
        "officer123", "ROLE_NESA_OFFICER");

    createUserIfNotExists(
        "District Inspector", "inspector",
        "inspector123", "ROLE_DISTRICT_INSPECTOR");

    createUserIfNotExists(
        "Head Teacher", "headteacher",
        "teacher123", "ROLE_HEAD_TEACHER");

    createUserIfNotExists(
        "Invigilator", "invigilator",
        "invigilator123", "ROLE_INVIGILATOR");

    System.out.println("✅ Default users created successfully.");
    System.out.println("   admin / admin123");
    System.out.println("   nesa.officer / officer123");
    System.out.println("   inspector / inspector123");
    System.out.println("   headteacher / teacher123");
    System.out.println("   invigilator / invigilator123");
  }

  /**
   * Creates a user only if their username does not already exist.
   *
   * @param fullName the full name of the user
   * @param username the login username
   * @param password the plain text password (will be encrypted)
   * @param role     the role assigned to the user
   */
  private void createUserIfNotExists(
      String fullName, String username,
      String password, String role) {

    if (!userRepository.existsByUsername(username)) {
      User user = new User();
      user.setFullName(fullName);
      user.setUsername(username);
      user.setPassword(passwordEncoder.encode(password));
      user.setRole(role);
      user.setActive(true);
      userRepository.save(user);
    }
  }
}
