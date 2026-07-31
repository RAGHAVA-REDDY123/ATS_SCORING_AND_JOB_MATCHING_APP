package com.Resume.ResumeAnalyzerApp.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.Resume.ResumeAnalyzerApp.auth.dto.AuthResponse;
import com.Resume.ResumeAnalyzerApp.auth.dto.LoginRequest;
import com.Resume.ResumeAnalyzerApp.auth.dto.RegisterRequest;
import com.Resume.ResumeAnalyzerApp.security.JwtService;
import com.Resume.ResumeAnalyzerApp.user.entity.User;
import com.Resume.ResumeAnalyzerApp.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService
{
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request)
    {
        if(userRepository.existsByEmail(request.getEmail()))
        {
            throw new RuntimeException("Email already registered.");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());

        return AuthResponse.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .email(user.getEmail())
                .token(token)
                .message("Registration Successful")
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request)
    {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid Email or Password"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword()))
        {
            throw new RuntimeException("Invalid Email or Password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return AuthResponse.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .email(user.getEmail())
                .token(token)
                .message("Login Successful")
                .build();
    }
}