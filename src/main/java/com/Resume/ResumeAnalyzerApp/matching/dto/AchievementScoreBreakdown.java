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
public class AchievementScoreBreakdown {
    private double score;
    private int weight;
    private double weightedScore;

    private List<String> matched;
}
