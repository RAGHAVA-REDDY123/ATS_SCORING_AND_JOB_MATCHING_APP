package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillScoreBreakdown {
    private double score;
    private int weight;
    private double weightedScore;

    private List<String> matchedRequired;
    private List<String> missingRequired;
    private List<String> matchedPreferred;
    private List<String> missingPreferred;
}
