package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationMatchResult {
    private boolean degreeMatched;
    private boolean fieldMatched;
    private boolean instituteMatched;
    private String matchedInstituteGroup;
    private java.util.List<String> preferredInstituteGroups;
    private String requiredDegree;
    private String candidateDegree;
    private String requiredField;
    private String candidateField;
    private boolean meetsRequirement;
    private double score;
    private String reason;
}
