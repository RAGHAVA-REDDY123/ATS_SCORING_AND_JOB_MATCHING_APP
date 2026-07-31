package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobMatchingResult {
    private SkillMatchResult skills;
    private SoftSkillMatchResult softSkills;
    private ExperienceMatchResult experience;
    private ProjectMatchResult projects;
    private EducationMatchResult education;
    private CertificationMatchResult certifications;
    private KeywordMatchResult keywords;
    private AchievementMatchResult achievements;
}
