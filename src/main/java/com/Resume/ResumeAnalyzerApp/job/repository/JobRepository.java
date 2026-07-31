package com.Resume.ResumeAnalyzerApp.job.repository;

import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.Resume.ResumeAnalyzerApp.job.entity.JobStatus;
import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatus(JobStatus status);

    @Query(value = """
        SELECT j FROM Job j 
        LEFT JOIN j.jobDescription jd 
        WHERE j.status = :status 
          AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) 
          AND (:jobType IS NULL OR j.jobType = :jobType) 
        ORDER BY (
          SELECT COUNT(rs.id) FROM JobRequiredSkill rs WHERE rs.jobDescription = jd AND LOWER(rs.name) IN :skills
        ) + (
          SELECT COUNT(t.id) FROM JobTechnology t WHERE t.jobDescription = jd AND LOWER(t.name) IN :skills
        ) DESC, j.id DESC
        """)
    List<Job> findCandidateJobsWithSkills(
        @Param("status") JobStatus status,
        @Param("location") String location,
        @Param("jobType") JobType jobType,
        @Param("skills") List<String> skills,
        Pageable pageable
    );

    @Query(value = """
        SELECT j FROM Job j 
        WHERE j.status = :status 
          AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) 
          AND (:jobType IS NULL OR j.jobType = :jobType) 
        ORDER BY j.id DESC
        """)
    List<Job> findCandidateJobsWithoutSkills(
        @Param("status") JobStatus status,
        @Param("location") String location,
        @Param("jobType") JobType jobType,
        Pageable pageable
    );
}
