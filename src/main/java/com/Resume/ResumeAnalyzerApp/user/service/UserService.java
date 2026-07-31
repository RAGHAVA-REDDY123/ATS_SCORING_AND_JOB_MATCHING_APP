package com.Resume.ResumeAnalyzerApp.user.service;

import com.Resume.ResumeAnalyzerApp.user.dto.UserResponse;
import com.Resume.ResumeAnalyzerApp.user.entity.User;

public interface UserService {

    UserResponse getUser(Long id);

    User getUserById(Long id);

    UserResponse getCurrentUser();

}