package com.Resume.ResumeAnalyzerApp.user.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.Resume.ResumeAnalyzerApp.user.dto.UserResponse;
import com.Resume.ResumeAnalyzerApp.user.entity.User;
import com.Resume.ResumeAnalyzerApp.user.repository.UserRepository;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse getUser(Long id) {

        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .build();
    }

    @Override
    public User getUserById(Long id) {

        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        return user;
    }

    @Override
    public UserResponse getCurrentUser()
    {

        // Will be implemented after Spring Security

        return null;
    }
}