package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceScoreBreakdown {
    private double score;
    private int weight;
    private double weightedScore;

    private double candidateYears;
    private double requiredYears;
    private boolean meetsRequirement;
}
