package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.JobMatchingResult;

public interface JobMatchingService {
    JobMatchingResult match(Long resumeId, Long jobDescriptionId);
}
