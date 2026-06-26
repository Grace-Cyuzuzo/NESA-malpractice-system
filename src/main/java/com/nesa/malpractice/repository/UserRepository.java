package com.nesa.malpractice.repository;

import com.nesa.malpractice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * Repository interface for User database operations.
 * Provides built-in CRUD operations via JpaRepository.
 *
 * @author Grace
 * @version 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  /**
   * Finds a user by their username.
   * Used during login authentication.
   *
   * @param username the username to search for
   * @return the user if found
   */
  Optional<User> findByUsername(String username);

  /**
   * Finds all users with a specific role.
   *
   * @param role the role to filter by
   * @return list of users with that role
   */
  List<User> findByRole(String role);

  /**
   * Checks if a username already exists.
   * Used when creating new users to avoid duplicates.
   *
   * @param username the username to check
   * @return true if username exists
   */
  boolean existsByUsername(String username);
}