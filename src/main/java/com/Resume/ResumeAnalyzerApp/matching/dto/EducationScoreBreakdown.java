package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationScoreBreakdown {
    private double score;
    private int weight;
    private double weightedScore;

    private boolean degreeMatched;
    private boolean fieldMatched;
    private boolean instituteMatched;

    private String requiredDegree;
    private String candidateDegree;
    private String requiredField;
    private String candidateField;

    private boolean meetsRequirement;
}
