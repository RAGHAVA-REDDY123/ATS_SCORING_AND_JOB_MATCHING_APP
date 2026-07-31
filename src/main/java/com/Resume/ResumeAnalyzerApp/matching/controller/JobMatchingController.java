package com.Resume.ResumeAnalyzerApp.matching.controller;

import com.Resume.ResumeAnalyzerApp.matching.dto.ATSScoreResult;
import com.Resume.ResumeAnalyzerApp.matching.dto.JobMatchingRequest;
import com.Resume.ResumeAnalyzerApp.matching.dto.JobMatchingResult;
import com.Resume.ResumeAnalyzerApp.scoring.ATSScoringService;
import com.Resume.ResumeAnalyzerApp.matching.service.JobMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
public class JobMatchingController {

    private final JobMatchingService jobMatchingService;
    private final ATSScoringService atsScoringService;

    @PostMapping("/match")
    public ResponseEntity<JobMatchingResult> match(@RequestBody JobMatchingRequest request) {
        JobMatchingResult result = jobMatchingService.match(request.getResumeId(), request.getJobDescriptionId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/score")
    public ResponseEntity<ATSScoreResult> score(@RequestBody JobMatchingRequest request) {
        ATSScoreResult scoreResult = atsScoringService.score(request.getResumeId(), request.getJobDescriptionId());
        return ResponseEntity.ok(scoreResult);
    }
}
