package com.Resume.ResumeAnalyzerApp.resume.repository;

import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeLink;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeLinkRepository extends JpaRepository<ResumeLink, Long> {
}
