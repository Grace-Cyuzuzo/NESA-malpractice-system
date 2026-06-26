package com.nesa.malpractice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.nesa.malpractice.model.User;
import com.nesa.malpractice.repository.UserRepository;

/**
 * Controller for system admin operations.
 * Handles user management — creating, viewing, and deactivating users.
 * Only accessible by users with ROLE_ADMIN.
 *
 * @author [Your Name]
 * @version 1.0
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * Displays the admin dashboard with all users.
   * URL: GET http://localhost:8080/admin
   *
   * @param model the Spring model
   * @return the admin dashboard HTML template
   */
  @GetMapping
  public String adminDashboard(
      Model model,
      org.springframework.security.core.Authentication authentication) {
    model.addAttribute("users", userRepository.findAll());
    model.addAttribute("newUser", new User());
    if (authentication != null) {
      model.addAttribute("username", authentication.getName());
    }
    return "admin-dashboard";
  }

  /**
   * Creates a new user account.
   * URL: POST http://localhost:8080/admin/users/create
   *
   * @param user the new user data from the form
   * @return redirect back to admin dashboard
   */
  @PostMapping("/users/create")
  public String createUser(@ModelAttribute User user) {
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setActive(true);
    userRepository.save(user);
    return "redirect:/admin";
  }

  /**
   * Toggles a user account between active and inactive.
   * URL: POST http://localhost:8080/admin/users/{id}/toggle
   *
   * @param id the ID of the user to toggle
   * @return redirect back to admin dashboard
   */
  @PostMapping("/users/{id}/toggle")
  public String toggleUser(@PathVariable Long id) {
    userRepository.findById(id).ifPresent(user -> {
      user.setActive(!user.isActive());
      userRepository.save(user);
    });
    return "redirect:/admin";
  }
}
