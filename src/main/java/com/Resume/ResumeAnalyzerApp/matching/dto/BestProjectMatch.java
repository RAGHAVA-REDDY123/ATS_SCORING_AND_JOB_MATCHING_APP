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
public class BestProjectMatch {
    private String name;
    private List<String> matchedTechnologies;
    private List<String> matchedFeatures;
    private List<String> matchedKeywords;
}
