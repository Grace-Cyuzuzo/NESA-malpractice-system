package com.nesa.malpractice.service;

import com.nesa.malpractice.model.User;
import com.nesa.malpractice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Custom implementation of Spring Security's UserDetailsService.
 * Tells Spring Security how to load a user from the database during login.
 * Spring Security calls this automatically when someone tries to log in.
 *
 * @author [Your Name]
 * @version 1.0
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

  @Autowired
  private UserRepository userRepository;

  /**
   * Loads a user by their username during login.
   * Spring Security calls this method automatically.
   *
   * @param username the username entered on the login form
   * @return UserDetails object containing username, password, and role
   * @throws UsernameNotFoundException if no user found with that username
   */
  @Override
  public UserDetails loadUserByUsername(String username)
      throws UsernameNotFoundException {

    User user = userRepository.findByUsername(username)
        .orElseThrow(() ->
            new UsernameNotFoundException("User not found: " + username));

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(),
        user.getPassword(),
        Collections.singletonList(
            new SimpleGrantedAuthority(user.getRole())
        )
    );
  }
}
