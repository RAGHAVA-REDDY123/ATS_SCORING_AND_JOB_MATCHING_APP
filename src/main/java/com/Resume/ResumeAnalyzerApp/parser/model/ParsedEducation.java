package com.Resume.ResumeAnalyzerApp.parser.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedEducation {
    private String institution;
    private String degree;
    private String fieldOfStudy;
    private String cgpa;
    private String startDate;
    private String endDate;
}
