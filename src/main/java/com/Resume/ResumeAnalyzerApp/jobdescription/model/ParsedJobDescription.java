package com.Resume.ResumeAnalyzerApp.jobdescription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedJobDescription {
    private String jobTitle;
    private String company;
    private String requiredExperience;
    private String requiredDegree;
    private String requiredField;
    private List<String> preferredInstituteGroups;
    private List<String> requiredSkills;
    private List<String> preferredSkills;
    private List<String> softSkills;
    private List<String> keywords;
    private List<String> technologies;
    private List<String> certifications;
    private List<String> responsibilities;
}
