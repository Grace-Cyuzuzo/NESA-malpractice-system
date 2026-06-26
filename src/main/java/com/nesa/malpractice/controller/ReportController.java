package com.nesa.malpractice.controller;

import com.nesa.malpractice.model.MalpracticeReport;
import com.nesa.malpractice.model.User;
import com.nesa.malpractice.repository.UserRepository;
import com.nesa.malpractice.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller class that handles all HTTP requests for the malpractice
 * reporting system. Maps URLs to the correct service methods and HTML pages.
 * Follows the MVC design pattern and Google Java Style Guide.
 *
 * @author Grace
 * @version 1.0
 */
@Controller
public class ReportController {

  /** Service layer that handles all business logic. Injected by Spring Boot. */
  @Autowired
  private ReportService reportService;

  /** Repository for user database operations. Injected by Spring Boot. */
  @Autowired
  private UserRepository userRepository;

  /** Password encoder for hashing passwords. Injected by Spring Boot. */
  @Autowired
  private PasswordEncoder passwordEncoder;

  // ─────────────────────────────────────────────────────────────
  // LOGIN PAGE
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the login page.
   * URL: GET http://localhost:8080/login
   *
   * @return the login HTML template
   */
  @GetMapping("/login")
  public String loginPage() {
    return "login";
  }

  // ─────────────────────────────────────────────────────────────
  // REGISTER PAGE
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the registration page.
   * URL: GET http://localhost:8080/register
   *
   * @return the register HTML template
   */
  @GetMapping("/register")
  public String showRegisterPage() {
    return "register";
  }

  /**
   * Processes the registration form.
   * URL: POST http://localhost:8080/register
   *
   * @param fullName        the full name of the new user
   * @param username        the chosen username
   * @param password        the chosen password
   * @param confirmPassword the confirmed password
   * @param role            the selected role
   * @param model           the Spring model
   * @return redirect to login on success, or back to register on error
   */
  @PostMapping("/register")
  public String processRegistration(
      @RequestParam String fullName,
      @RequestParam String username,
      @RequestParam String password,
      @RequestParam String confirmPassword,
      @RequestParam String role,
      Model model) {

    // Check if passwords match
    if (!password.equals(confirmPassword)) {
      model.addAttribute("error",
          "Passwords do not match. Please try again.");
      return "register";
    }

    // Check if username already exists
    if (userRepository.existsByUsername(username)) {
      model.addAttribute("error",
          "Username already taken. Please choose a different one.");
      return "register";
    }

    // Create and save the new user
    User newUser = new User();
    newUser.setFullName(fullName);
    newUser.setUsername(username);
    newUser.setPassword(passwordEncoder.encode(password));
    newUser.setRole(role);
    newUser.setActive(true);
    userRepository.save(newUser);

    return "redirect:/login?registered=true";
  }

  // ─────────────────────────────────────────────────────────────
  // HOME PAGE
  // ─────────────────────────────────────────────────────────────

  /**
   * Redirects the home page to the dashboard.
   * URL: GET http://localhost:8080/
   *
   * @return redirect to dashboard
   */
  @GetMapping("/")
  public String homePage() {
    return "redirect:/dashboard";
  }

  // ─────────────────────────────────────────────────────────────
  // DASHBOARD
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the dashboard after successful login.
   * URL: GET http://localhost:8080/dashboard
   *
   * @param model the Spring model
   * @return the dashboard HTML template
   */
  @GetMapping("/dashboard")
public String dashboard(
    Model model,
    org.springframework.security.core.Authentication authentication) {

  // Get the role of the currently logged-in user
  String role = authentication.getAuthorities()
      .iterator().next().getAuthority();

  // Load report counts for all dashboards
  List<MalpracticeReport> reports = reportService.getAllReports();
  model.addAttribute("reports", reports);
  model.addAttribute("totalCount", reports.size());
  model.addAttribute("pendingCount",
      reportService.getReportsByStatus("PENDING").size());
  model.addAttribute("investigatingCount",
      reportService.getReportsByStatus("UNDER_INVESTIGATION").size());
  model.addAttribute("resolvedCount",
      reportService.getReportsByStatus("RESOLVED").size());
  model.addAttribute("username",
      authentication.getName());

  // Redirect to the correct dashboard based on role
  switch (role) {
    case "ROLE_ADMIN":
      return "dashboard-admin";
    case "ROLE_NESA_OFFICER":
      return "dashboard-officer";
    case "ROLE_DISTRICT_INSPECTOR":
      return "dashboard-inspector";
    case "ROLE_HEAD_TEACHER":
      return "dashboard-teacher";
    case "ROLE_INVIGILATOR":
      return "dashboard-invigilator";
    default:
      return "dashboard";
  }
}

  // ─────────────────────────────────────────────────────────────
  // SUBMIT REPORT
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the blank malpractice report submission form.
   * URL: GET http://localhost:8080/reports/new
   *
   * @param model the Spring model used to pass data to the HTML page
   * @return the name of the submit-report HTML template
   */
  @GetMapping("/reports/new")
  public String showSubmitForm(
      Model model,
      org.springframework.security.core.Authentication authentication) {
    model.addAttribute("report", new MalpracticeReport());
    if (authentication != null) {
      model.addAttribute("username", authentication.getName());
    }
    return "submit-report";
  }

  /**
   * Processes the submitted malpractice report form.
   * URL: POST http://localhost:8080/reports
   *
   * @param report        the report data submitted from the form
   * @param bindingResult holds any validation errors
   * @param model         the Spring model
   * @return redirect to reports list on success, or back to form on error
   */
  @PostMapping("/reports")
  public String submitReport(
      @Valid @ModelAttribute("report") MalpracticeReport report,
      BindingResult bindingResult,
      Model model) {

    if (bindingResult.hasErrors()) {
      return "submit-report";
    }

    reportService.submitReport(report);
    return "redirect:/reports";
  }

  // ─────────────────────────────────────────────────────────────
  // VIEW ALL REPORTS
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the list of all submitted malpractice reports.
   * URL: GET http://localhost:8080/reports
   *
   * @param status   optional status filter
   * @param district optional district filter
   * @param model    the Spring model
   * @return the reports-list HTML template
   */
  @GetMapping("/reports")
  public String viewAllReports(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String district,
      Model model,
      org.springframework.security.core.Authentication authentication) {

    List<MalpracticeReport> reports;

    if (status != null && !status.isEmpty()) {
      reports = reportService.getReportsByStatus(status);
      model.addAttribute("activeFilter", "Status: " + status);
    } else if (district != null && !district.isEmpty()) {
      reports = reportService.getReportsByDistrict(district);
      model.addAttribute("activeFilter", "District: " + district);
    } else {
      reports = reportService.getAllReports();
      model.addAttribute("activeFilter", "All Reports");
    }

    model.addAttribute("reports", reports);
    model.addAttribute("totalCount", reports.size());
    if (authentication != null) {
      model.addAttribute("username", authentication.getName());
    }
    return "reports-list";
  }

  // ─────────────────────────────────────────────────────────────
  // VIEW SINGLE REPORT
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the full details of a single malpractice report.
   * URL: GET http://localhost:8080/reports/{id}
   *
   * @param id    the ID of the report
   * @param model the Spring model
   * @return the report-detail HTML template
   */
  @GetMapping("/reports/{id}")
  public String viewReportDetail(
      @PathVariable Long id,
      Model model,
      org.springframework.security.core.Authentication authentication) {
    MalpracticeReport report = reportService.getReportById(id);

    if (report == null) {
      return "redirect:/reports";
    }

    model.addAttribute("report", report);
    if (authentication != null) {
      model.addAttribute("username", authentication.getName());
      // Pass the user role so the template can show/hide forms
      String role = authentication.getAuthorities()
          .iterator().next().getAuthority();
      model.addAttribute("userRole", role);
    }
    return "report-detail";
  }

  // ─────────────────────────────────────────────────────────────
  // UPDATE CASE STATUS
  // ─────────────────────────────────────────────────────────────

  /**
   * Processes the status update submitted by a NESA Officer.
   * URL: POST http://localhost:8080/reports/{id}/update-status
   *
   * @param id                   the ID of the report
   * @param newStatus            the new status
   * @param investigationNotes   notes by the officer
   * @param assignedInvestigator investigator name
   * @return redirect to the report detail page
   */
  @PostMapping("/reports/{id}/update-status")
  public String updateReportStatus(
      @PathVariable Long id,
      @RequestParam String newStatus,
      @RequestParam(required = false) String investigationNotes,
      @RequestParam(required = false) String assignedInvestigator) {

    reportService.updateReportStatus(
        id, newStatus, investigationNotes, assignedInvestigator);
    return "redirect:/reports/" + id;
  }

  // ─────────────────────────────────────────────────────────────
  // RECORD SANCTION DECISION
  // ─────────────────────────────────────────────────────────────

  /**
   * Records the final sanction decision for a case.
   * URL: POST http://localhost:8080/reports/{id}/sanction
   *
   * @param id               the ID of the report
   * @param sanctionDecision the final decision text
   * @return redirect to the report detail page
   */
  @PostMapping("/reports/{id}/sanction")
  public String recordSanction(
      @PathVariable Long id,
      @RequestParam String sanctionDecision) {

    reportService.recordSanctionDecision(id, sanctionDecision);
    return "redirect:/reports/" + id;
  }

  // ─────────────────────────────────────────────────────────────
  // STATISTICS
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays the statistics dashboard.
   * URL: GET http://localhost:8080/statistics
   *
   * @param model the Spring model
   * @return the statistics HTML template
   */
  @GetMapping("/statistics")
  public String viewStatistics(
      Model model,
      org.springframework.security.core.Authentication authentication) {
    Map<String, Object> stats = reportService.getStatistics();
    model.addAttribute("stats", stats);
    if (authentication != null) {
      model.addAttribute("username", authentication.getName());
    }
    return "statistics";
  }

  // ─────────────────────────────────────────────────────────────
  // ACCESS DENIED PAGE
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays a friendly access denied page instead of a 403 error.
   * URL: GET http://localhost:8080/access-denied
   *
   * @return the access-denied HTML template
   */
  
  

  // ─────────────────────────────────────────────────────────────
  // ACCESS DENIED PAGE
  // ─────────────────────────────────────────────────────────────

  /**
   * Displays a friendly access-denied page when a user tries to
   * access a page they do not have permission for.
   * URL: GET http://localhost:8080/access-denied
   *
   * @return the access-denied HTML template
   */
  @GetMapping("/access-denied")
  public String accessDenied() {
    return "access-denied";
  }
}