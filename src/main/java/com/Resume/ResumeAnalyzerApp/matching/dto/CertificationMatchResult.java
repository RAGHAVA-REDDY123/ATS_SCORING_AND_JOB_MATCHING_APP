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
public class CertificationMatchResult {
    private List<String> matched;
    private List<String> missing;
    private List<String> missingRequired;
    private List<String> missingPreferred;
    private double score;
}
