package com.example.LabAPI.service;

import org.springframework.stereotype.Service;

import com.example.LabAPI.model.User;
import com.example.LabAPI.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {

        return userRepository.save(user);
    }

    public User authenticate(String email, String rawPassword) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            
            return null; 
        }

    
    
        if (user.getPassword().equals(rawPassword)) {
            return user;
        } else {
            return null;
        }
    }
}
