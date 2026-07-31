package com.Resume.ResumeAnalyzerApp.job.controller;

import com.Resume.ResumeAnalyzerApp.job.dto.CreateJobRequest;
import com.Resume.ResumeAnalyzerApp.job.dto.JobResponse;
import com.Resume.ResumeAnalyzerApp.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest request) throws IOException {
        JobResponse response = jobService.createJob(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        List<JobResponse> responses = jobService.getAllActiveJobs();
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<JobResponse> closeJob(@PathVariable Long id) {
        JobResponse response = jobService.closeJob(id);
        return ResponseEntity.ok(response);
    }
}
