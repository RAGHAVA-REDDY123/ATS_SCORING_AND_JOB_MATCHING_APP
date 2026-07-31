package com.Resume.ResumeAnalyzerApp.job.service;

import com.Resume.ResumeAnalyzerApp.job.dto.CreateJobRequest;
import com.Resume.ResumeAnalyzerApp.job.dto.JobResponse;
import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.Resume.ResumeAnalyzerApp.job.entity.JobStatus;
import com.Resume.ResumeAnalyzerApp.job.repository.JobRepository;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.mapper.JobDescriptionMapper;
import com.Resume.ResumeAnalyzerApp.jobdescription.model.ParsedJobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.service.JobDescriptionParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobDescriptionParserService jdParserService;
    private final JobDescriptionMapper jdMapper;
    private final com.Resume.ResumeAnalyzerApp.cache.ATSCacheService atsCacheService;

    @Override
    public JobResponse createJob(CreateJobRequest request) throws IOException {
        validateRequest(request);

        // 1. LLM JD parsing, JSON validation & alias normalization happens outside DB transaction
        ParsedJobDescription parsedJd = jdParserService.parse(request.getDescription());
        JobDescription jobDescription = jdMapper.toEntity(parsedJd);

        // 2. Save Job + JobDescription atomically inside DB transaction
        return saveJobAtomic(request, jobDescription);
    }

    @Transactional
    public JobResponse saveJobAtomic(CreateJobRequest request, JobDescription jobDescription) {
        Job job = Job.builder()
                .title(request.getTitle().trim())
                .company(request.getCompany().trim())
                .location(request.getLocation() != null ? request.getLocation().trim() : null)
                .jobType(request.getJobType())
                .rawDescription(request.getDescription())
                .status(JobStatus.ACTIVE)
                .build();

        if (jobDescription != null) {
            jobDescription.setJob(job);
            job.setJobDescription(jobDescription);
        }

        Job savedJob = jobRepository.save(job);
        atsCacheService.evictByJobId(savedJob.getId());
        if (savedJob.getJobDescription() != null) {
            atsCacheService.evictByJobId(savedJob.getJobDescription().getId());
        }
        return JobResponse.fromEntity(savedJob);
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found with id: " + id));
        return JobResponse.fromEntity(job);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getAllActiveJobs() {
        return jobRepository.findByStatus(JobStatus.ACTIVE).stream()
                .map(JobResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public JobResponse closeJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found with id: " + id));

        job.setStatus(JobStatus.CLOSED);
        Job updatedJob = jobRepository.save(job);
        atsCacheService.evictByJobId(id);
        if (updatedJob.getJobDescription() != null) {
            atsCacheService.evictByJobId(updatedJob.getJobDescription().getId());
        }
        return JobResponse.fromEntity(updatedJob);
    }

    private void validateRequest(CreateJobRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("CreateJobRequest cannot be null");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (request.getCompany() == null || request.getCompany().isBlank()) {
            throw new IllegalArgumentException("Company must not be blank");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new IllegalArgumentException("Description must not be blank");
        }
        if (request.getJobType() == null) {
            throw new IllegalArgumentException("Job type must be valid");
        }
    }
}
