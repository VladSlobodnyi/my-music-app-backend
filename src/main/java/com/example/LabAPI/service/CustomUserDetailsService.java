package com.example.LabAPI.service;

import com.example.LabAPI.model.User;
import com.example.LabAPI.repository.UserRepository;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found with email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });

        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        return new CustomUserDetails(user);
    }

    
    @Getter
    public static class CustomUserDetails extends org.springframework.security.core.userdetails.User {
        private final Long id;
        private final String email;

        public CustomUserDetails(User user) {
            super(
                user.getEmail(), 
                user.getPassword(), 
                true, 
                true, 
                true, 
                true, 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
            );
            this.id = user.getId();
            this.email = user.getEmail();
        }
    }
}