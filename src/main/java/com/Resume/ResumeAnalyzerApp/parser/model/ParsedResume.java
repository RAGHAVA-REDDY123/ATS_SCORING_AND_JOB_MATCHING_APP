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
public class ParsedResume {
    private String name;
    private String email;
    private String phone;
    private String summary;

    @Builder.Default
    private List<String> summaryTechnologies = new ArrayList<>();

    @Builder.Default
    private List<ParsedSkill> skills = new ArrayList<>();

    @Builder.Default
    private List<ParsedProject> projects = new ArrayList<>();

    @Builder.Default
    private List<ParsedExperience> experiences = new ArrayList<>();

    @Builder.Default
    private List<ParsedEducation> education = new ArrayList<>();

    @Builder.Default
    private List<ParsedCertification> certifications = new ArrayList<>();

    @Builder.Default
    private List<ParsedLink> links = new ArrayList<>();

    @Builder.Default
    private List<ParsedCodingProfile> codingProfiles = new ArrayList<>();
    
    @Builder.Default
    private List<String> achievements = new ArrayList<>();

    @Builder.Default
    private List<String> extracurriculars = new ArrayList<>();
}
