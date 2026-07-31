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
public class SkillMatchResult {
    private List<String> matchedRequired;
    private List<String> missingRequired;
    private List<String> matchedPreferred;
    private List<String> missingPreferred;
    private List<String> matched;
    private List<String> missing;
    private List<String> extra;
    private double score;
}
