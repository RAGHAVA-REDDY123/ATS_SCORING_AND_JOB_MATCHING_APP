package com.Resume.ResumeAnalyzerApp.resume.repository;

import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeProjectRepository extends JpaRepository<ResumeProject, Long> {
}
