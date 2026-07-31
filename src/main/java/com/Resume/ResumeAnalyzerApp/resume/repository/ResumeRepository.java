package com.Resume.ResumeAnalyzerApp.resume.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.user.entity.User;

import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long>
{

    Optional<Resume> findFirstByUser(User user);

}