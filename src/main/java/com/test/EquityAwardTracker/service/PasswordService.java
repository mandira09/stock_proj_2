package com.test.EquityAwardTracker.service;

import com.test.EquityAwardTracker.dto.ForgetPasswordRequest;
import com.test.EquityAwardTracker.entity.Users;
import com.test.EquityAwardTracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public PasswordService(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void resetPassword(ForgetPasswordRequest request) {

        String username = request.getUsername().trim().toUpperCase();

        Users user = userRepository.findByUsername(username);
        if(user == null){
            throw new RuntimeException("User not found with this username");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }
}
