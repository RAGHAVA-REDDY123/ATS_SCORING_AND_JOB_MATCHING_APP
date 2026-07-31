package com.Resume.ResumeAnalyzerApp.jobdescription.repository;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobDescriptionRepository extends JpaRepository<JobDescription, Long> {
}
