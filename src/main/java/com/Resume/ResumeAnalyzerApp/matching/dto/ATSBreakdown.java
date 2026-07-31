package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ATSBreakdown {
    private SkillScoreBreakdown skills;
    private SoftSkillScoreBreakdown softSkills;
    private ExperienceScoreBreakdown experience;
    private ProjectScoreBreakdown projects;
    private EducationScoreBreakdown education;
    private CertificationScoreBreakdown certifications;
    private KeywordScoreBreakdown keywords;
    private AchievementScoreBreakdown achievements;
}
