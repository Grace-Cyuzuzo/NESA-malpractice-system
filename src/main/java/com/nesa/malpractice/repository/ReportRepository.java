package com.nesa.malpractice.repository;

import com.nesa.malpractice.model.MalpracticeReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for MalpracticeReport database operations.
 * Extends JpaRepository which provides built-in CRUD operations automatically.
 * Spring Boot generates the actual implementation at runtime.
 *
 * @author Grace
 * @version 1.0
 */
@Repository
public interface ReportRepository extends JpaRepository<MalpracticeReport, Long> {

  /**
   * Finds all reports that match a given status.
   * Example: findByStatus("PENDING") returns all pending reports.
   *
   * @param status the status to filter by
   * @return list of reports matching the given status
   */
  List<MalpracticeReport> findByStatus(String status);

  /**
   * Finds all reports submitted from a specific school.
   *
   * @param school the school name to search for
   * @return list of reports from that school
   */
  List<MalpracticeReport> findBySchool(String school);

  /**
   * Finds all reports from a specific district.
   *
   * @param district the district name to search for
   * @return list of reports from that district
   */
  List<MalpracticeReport> findByDistrict(String district);

  /**
   * Finds all reports for a specific exam level (P6, S3, or S6).
   *
   * @param examLevel the exam level to filter by
   * @return list of reports for that exam level
   */
  List<MalpracticeReport> findByExamLevel(String examLevel);

  /**
   * Counts how many reports exist for each status.
   * Used for the statistics dashboard.
   * Returns a list where each row contains [status, count].
   *
   * @return list of object arrays containing status and count
   */
  @Query("SELECT r.status, COUNT(r) FROM MalpracticeReport r GROUP BY r.status")
  List<Object[]> countByStatus();

  /**
   * Counts how many reports exist per district.
   * Used for generating national statistics reports.
   * Returns a list where each row contains [district, count].
   *
   * @return list of object arrays containing district and count
   */
  @Query("SELECT r.district, COUNT(r) FROM MalpracticeReport r GROUP BY r.district")
  List<Object[]> countByDistrict();
}
