package com.example.LabAPI.service;

import com.example.LabAPI.model.User;
import com.example.LabAPI.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 
     * @param user 
     * @return 
     * @throws IllegalArgumentException
     */
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("Registration failed: email already exists - {}", user.getEmail());
            throw new IllegalArgumentException("Email already exists");
        }
        
        if (userRepository.existsByUsername(user.getUsername())) {
            log.warn("Registration failed: username already exists - {}", user.getUsername());
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        User savedUser = userRepository.save(user);
        log.info("New user registered: {} (ID: {})", savedUser.getEmail(), savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * 
     * @param email 
     * @return 
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * 
     * @param id 
     * @return 
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * 
     * @param userId 
     * @param newPassword 
     * @return 
     */
    public boolean updatePassword(Long userId, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            log.info("Password updated for user ID: {}", userId);
            return true;
        }
        
        log.warn("Password update failed: user not found with ID: {}", userId);
        return false;
    }
    
    /**
     * Check if email exists
     * @param email the email to check
     * @return true if email exists
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * Check if username exists
     * @param username the username to check
     * @return true if username exists
     */
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
}
