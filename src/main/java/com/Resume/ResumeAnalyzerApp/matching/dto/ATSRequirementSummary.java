package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ATSRequirementSummary {
    private int matchedRequirements;
    private int totalRequirements;
    private int missingRequiredRequirements;
    private int missingPreferredRequirements;
}
