package com.nesa.malpractice.service;

import com.nesa.malpractice.model.MalpracticeReport;
import com.nesa.malpractice.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service class containing all business logic for malpractice report operations.
 * Acts as the middle layer between the Controller and the Repository.
 * Follows the MVC design pattern and Google Java Style Guide.
 *
 * @author Grace
 * @version 1.0
 */
@Service
public class ReportService {

  /** Repository used to access the database. Injected by Spring Boot automatically. */
  @Autowired
  private ReportRepository reportRepository;

  /**
   * Saves a new malpractice report to the database.
   * The report status is automatically set to PENDING by the model.
   *
   * @param report the malpractice report to save
   * @return the saved report with its generated ID
   */
  public MalpracticeReport submitReport(MalpracticeReport report) {
    return reportRepository.save(report);
  }

  /**
   * Retrieves all malpractice reports from the database.
   * Ordered by creation date — most recent first.
   *
   * @return list of all malpractice reports
   */
  public List<MalpracticeReport> getAllReports() {
    return reportRepository.findAll();
  }

  /**
   * Retrieves a single malpractice report by its ID.
   *
   * @param id the unique identifier of the report
   * @return the report if found, or null if not found
   */
  public MalpracticeReport getReportById(Long id) {
    Optional<MalpracticeReport> report = reportRepository.findById(id);
    return report.orElse(null);
  }

  /**
   * Retrieves all reports that match a given status.
   *
   * @param status the status to filter by (PENDING, UNDER_INVESTIGATION, RESOLVED)
   * @return list of reports with the given status
   */
  public List<MalpracticeReport> getReportsByStatus(String status) {
    return reportRepository.findByStatus(status);
  }

  /**
   * Retrieves all reports from a specific district.
   *
   * @param district the district name to filter by
   * @return list of reports from that district
   */
  public List<MalpracticeReport> getReportsByDistrict(String district) {
    return reportRepository.findByDistrict(district);
  }

  /**
   * Updates the status and investigation details of an existing report.
   * This is used by NESA Officers when reviewing and investigating cases.
   *
   * @param id                  the ID of the report to update
   * @param newStatus           the new status to set
   * @param investigationNotes  notes added by the NESA officer
   * @param assignedInvestigator name of the investigator assigned
   * @return the updated report, or null if report was not found
   */
  public MalpracticeReport updateReportStatus(
      Long id,
      String newStatus,
      String investigationNotes,
      String assignedInvestigator) {

    MalpracticeReport report = getReportById(id);

    if (report == null) {
      return null;
    }

    report.setStatus(newStatus);
    report.setInvestigationNotes(investigationNotes);
    report.setAssignedInvestigator(assignedInvestigator);

    return reportRepository.save(report);
  }

  /**
   * Records the final sanction decision for a resolved case.
   * Sets the status to RESOLVED and stores the decision text.
   *
   * @param id               the ID of the report
   * @param sanctionDecision the final sanction decision text
   * @return the updated report, or null if report was not found
   */
  public MalpracticeReport recordSanctionDecision(Long id, String sanctionDecision) {
    MalpracticeReport report = getReportById(id);

    if (report == null) {
      return null;
    }

    report.setSanctionDecision(sanctionDecision);
    report.setStatus("RESOLVED");

    return reportRepository.save(report);
  }

  /**
   * Generates statistics about malpractice reports.
   * Returns counts grouped by status and by district.
   * Used for the statistics dashboard by NESA Officers.
   *
   * @return a map containing statistics data
   */
  public Map<String, Object> getStatistics() {
    Map<String, Object> stats = new HashMap<>();

    // Total number of reports
    stats.put("totalReports", reportRepository.count());

    // Count by status
    Map<String, Long> statusCounts = new HashMap<>();
    List<Object[]> statusResults = reportRepository.countByStatus();
    for (Object[] row : statusResults) {
      statusCounts.put((String) row[0], (Long) row[1]);
    }
    stats.put("byStatus", statusCounts);

    // Count by district
    Map<String, Long> districtCounts = new HashMap<>();
    List<Object[]> districtResults = reportRepository.countByDistrict();
    for (Object[] row : districtResults) {
      districtCounts.put((String) row[0], (Long) row[1]);
    }
    stats.put("byDistrict", districtCounts);

    return stats;
  }
}
