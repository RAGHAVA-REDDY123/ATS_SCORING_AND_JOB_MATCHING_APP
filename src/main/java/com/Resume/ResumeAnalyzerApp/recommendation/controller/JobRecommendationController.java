package com.Resume.ResumeAnalyzerApp.recommendation.controller;

import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import com.Resume.ResumeAnalyzerApp.recommendation.dto.JobRecommendationResponse;
import com.Resume.ResumeAnalyzerApp.recommendation.service.JobRecommendationService;
import com.Resume.ResumeAnalyzerApp.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class JobRecommendationController {

    private final JobRecommendationService recommendationService;

    @GetMapping("/resumes/{resumeId}")
    public ResponseEntity<List<JobRecommendationResponse>> getRecommendationsForResume(
            @PathVariable Long resumeId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) String degree,
            @RequestParam(required = false, defaultValue = "5") Integer limit,
            @AuthenticationPrincipal User currentUser) {

        List<JobRecommendationResponse> recommendations = recommendationService.getRecommendations(
                resumeId,
                location,
                jobType,
                minExperience,
                maxExperience,
                degree,
                limit,
                currentUser
        );

        return ResponseEntity.ok(recommendations);
    }
}
