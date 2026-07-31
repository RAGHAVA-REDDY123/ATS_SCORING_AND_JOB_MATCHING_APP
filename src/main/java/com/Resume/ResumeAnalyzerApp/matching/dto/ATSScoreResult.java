package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ATSScoreResult {
    private int atsScore;
    private MatchLevel matchLevel;
    private EligibilityResult eligibility;
    private ATSRequirementSummary summary;
    private ATSBreakdown breakdown;
    private ATSGapResult gaps;
}
