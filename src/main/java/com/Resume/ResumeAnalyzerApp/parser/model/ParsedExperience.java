package com.Resume.ResumeAnalyzerApp.parser.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedExperience {
    private String company;
    private String role;
    private String location;
    private String startDate;
    private String endDate;
    private Double yearsOfExperience;
    private String description;

    @Builder.Default
    private List<String> technologies = new ArrayList<>();
}
