package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobPreferredSkill;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobRequiredSkill;
import com.Resume.ResumeAnalyzerApp.matching.dto.SkillMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkillMatcherTest {

    private SkillMatcher skillMatcher;

    @BeforeEach
    void setUp() {
        skillMatcher = new SkillMatcher();
    }

    @Test
    @DisplayName("Should return empty result when resume or job description is null")
    void shouldReturnEmptyResultWhenInputsAreNull() {
        SkillMatchResult result = skillMatcher.match(null, null);
        assertNotNull(result);
        assertEquals(0.0, result.getScore());
        assertTrue(result.getMatchedRequired().isEmpty());
    }

    @Test
    @DisplayName("Should match required skills when candidate possesses them")
    void shouldMatchRequiredSkillWhenCandidateHasSkill() {

        Resume resume = new Resume();
        resume.setSkills(List.of(
                createResumeSkill("Java"),
                createResumeSkill("Spring Boot"),
                createResumeSkill("Redis")
        ));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(
                createRequiredSkill("Java"),
                createRequiredSkill("Spring Boot")
        ));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(2, result.getMatchedRequired().size());
        assertTrue(result.getMatchedRequired().contains("Java"));
        assertTrue(result.getMatchedRequired().contains("Spring Boot"));
        assertTrue(result.getMissingRequired().isEmpty());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should mark required skill as missing when candidate lacks it")
    void shouldMarkRequiredSkillAsMissing() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("Java")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(
                createRequiredSkill("Java"),
                createRequiredSkill("Docker")
        ));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(1, result.getMatchedRequired().size());
        assertTrue(result.getMatchedRequired().contains("Java"));
        assertEquals(1, result.getMissingRequired().size());
        assertTrue(result.getMissingRequired().contains("Docker"));
        assertEquals(50.0, result.getScore());
    }

    @Test
    @DisplayName("Should correctly handle preferred skills matched and missing")
    void shouldHandlePreferredSkills() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("AWS")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(createRequiredSkill("AWS")));
        jd.setPreferredSkills(List.of(
                createPreferredSkill("Kubernetes"),
                createPreferredSkill("Docker")
        ));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(1, result.getMatchedRequired().size());
        assertTrue(result.getMatchedPreferred().isEmpty());
        assertEquals(2, result.getMissingPreferred().size());
        // score calculation: 75% for 100% required + 25% for 0% preferred = 75.0
        assertEquals(75.0, result.getScore());
    }

    @Test
    @DisplayName("Should return 100.0 score when all required and preferred skills are matched")
    void shouldMatchAllSkills() {
        Resume resume = new Resume();
        resume.setSkills(List.of(
                createResumeSkill("Java"),
                createResumeSkill("Redis")
        ));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(createRequiredSkill("Java")));
        jd.setPreferredSkills(List.of(createPreferredSkill("Redis")));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(100.0, result.getScore());
        assertEquals(0, result.getMissingRequired().size());
        assertEquals(0, result.getMissingPreferred().size());
    }

    @Test
    @DisplayName("Should return 0.0 score when no skills match")
    void shouldMatchNoSkills() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("Python")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(createRequiredSkill("Java")));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(0.0, result.getScore());
        assertEquals(1, result.getMissingRequired().size());
    }

    @Test
    @DisplayName("Should return 100.0 score when job description specifies no skills")
    void shouldHandleEmptyRequirements() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("Java")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(Collections.emptyList());
        jd.setPreferredSkills(Collections.emptyList());

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should match skills regardless of case or trailing whitespace")
    void shouldHandleNormalizedAndCaseInsensitiveMatching() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("  spring boot  ")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(createRequiredSkill("Spring Boot")));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(1, result.getMatchedRequired().size());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should prevent false positive matches like Java vs JavaScript")
    void shouldPreventFalsePositiveMatches() {
        Resume resume = new Resume();
        resume.setSkills(List.of(createResumeSkill("JavaScript")));

        JobDescription jd = new JobDescription();
        jd.setRequiredSkills(List.of(createRequiredSkill("Java")));

        SkillMatchResult result = skillMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.getMatchedRequired().isEmpty());
        assertEquals(1, result.getMissingRequired().size());
        assertEquals(0.0, result.getScore());
    }

    private ResumeSkill createResumeSkill(String name) {
        ResumeSkill skill = new ResumeSkill();
        skill.setName(name);
        return skill;
    }

    private JobRequiredSkill createRequiredSkill(String name) {
        JobRequiredSkill skill = new JobRequiredSkill();
        skill.setName(name);
        return skill;
    }

    private JobPreferredSkill createPreferredSkill(String name) {
        JobPreferredSkill skill = new JobPreferredSkill();
        skill.setName(name);
        return skill;
    }
}
