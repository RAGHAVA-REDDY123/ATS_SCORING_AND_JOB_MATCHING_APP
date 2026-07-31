package com.Resume.ResumeAnalyzerApp.resume.repository;

import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeExperienceRepository extends JpaRepository<ResumeExperience, Long> {
}
