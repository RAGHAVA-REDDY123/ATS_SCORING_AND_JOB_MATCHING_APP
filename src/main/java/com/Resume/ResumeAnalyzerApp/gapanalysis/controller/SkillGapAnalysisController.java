package com.Resume.ResumeAnalyzerApp.gapanalysis.controller;

import com.Resume.ResumeAnalyzerApp.gapanalysis.dto.SkillGapAnalysisResponse;
import com.Resume.ResumeAnalyzerApp.gapanalysis.service.SkillGapAnalysisService;
import com.Resume.ResumeAnalyzerApp.matching.dto.JobMatchingRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gap-analysis")
@RequiredArgsConstructor
public class SkillGapAnalysisController {

    private final SkillGapAnalysisService gapAnalysisService;

    @GetMapping
    public ResponseEntity<SkillGapAnalysisResponse> getGapAnalysis(
            @RequestParam(name = "resumeId", required = false) Long resumeId,
            @RequestParam(name = "jobId", required = false) Long jobId,
            @RequestParam(name = "jobDescriptionId", required = false) Long jobDescriptionId) {

        Long effectiveJobId = jobId != null ? jobId : jobDescriptionId;
        if (resumeId == null || effectiveJobId == null) {
            throw new IllegalArgumentException("Both 'resumeId' and 'jobId' (or 'jobDescriptionId') parameters must be provided.");
        }

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(resumeId, effectiveJobId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<SkillGapAnalysisResponse> postGapAnalysis(
            @RequestBody JobMatchingRequest request) {
        if (request == null || request.getResumeId() == null || request.getJobDescriptionId() == null) {
            throw new IllegalArgumentException("Both 'resumeId' and 'jobDescriptionId' are required in request body.");
        }

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(request.getResumeId(), request.getJobDescriptionId());
        return ResponseEntity.ok(response);
    }
}
