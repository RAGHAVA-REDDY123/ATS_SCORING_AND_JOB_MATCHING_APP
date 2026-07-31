package com.Resume.ResumeAnalyzerApp.resume.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.resume.dto.ResumeResponse;
import com.Resume.ResumeAnalyzerApp.user.entity.User;


public interface ResumeProcessingService {

    ResumeResponse uploadResume(MultipartFile file, User user);

    ParsedResume parseResume(Long resumeId, User user);

    ResumeResponse getResume(User user);

    void deleteResume(User user);

    Resource downloadResume(User user);
}