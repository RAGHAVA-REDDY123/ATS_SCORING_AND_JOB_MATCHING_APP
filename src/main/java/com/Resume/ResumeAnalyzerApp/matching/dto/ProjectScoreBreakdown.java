package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectScoreBreakdown {
    private double score;
    private int weight;
    private double weightedScore;

    private BestProjectMatch bestProject;
}
