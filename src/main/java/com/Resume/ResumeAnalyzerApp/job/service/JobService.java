package com.Resume.ResumeAnalyzerApp.job.service;

import com.Resume.ResumeAnalyzerApp.job.dto.CreateJobRequest;
import com.Resume.ResumeAnalyzerApp.job.dto.JobResponse;

import java.io.IOException;
import java.util.List;

public interface JobService {
    JobResponse createJob(CreateJobRequest request) throws IOException;
    JobResponse getJobById(Long id);
    List<JobResponse> getAllActiveJobs();
    JobResponse closeJob(Long id);
}
