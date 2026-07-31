package com.Resume.ResumeAnalyzerApp.recommendation.dto;

import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import com.Resume.ResumeAnalyzerApp.matching.dto.ATSScoreResult;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRecommendationResponse {

    private Long jobId;
    private String title;
    private String company;
    private String location;
    private JobType jobType;
    private ATSScoreResult match;
}
