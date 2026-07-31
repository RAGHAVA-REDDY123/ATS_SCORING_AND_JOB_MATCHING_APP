package com.Resume.ResumeAnalyzerApp.auth.service;

import com.Resume.ResumeAnalyzerApp.auth.dto.AuthResponse;
import com.Resume.ResumeAnalyzerApp.auth.dto.LoginRequest;
import com.Resume.ResumeAnalyzerApp.auth.dto.RegisterRequest;

public interface AuthService
{
    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}