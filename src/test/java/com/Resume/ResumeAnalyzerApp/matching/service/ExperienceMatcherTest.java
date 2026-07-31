package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.matching.dto.ExperienceMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExperienceMatcherTest {

    private ExperienceMatcher experienceMatcher;

    @BeforeEach
    void setUp() {
        experienceMatcher = new ExperienceMatcher();
    }

    @Test
    @DisplayName("Should return default result when inputs are null")
    void shouldReturnDefaultResultWhenInputsAreNull() {
        ExperienceMatchResult result = experienceMatcher.match(null, null);
        assertNotNull(result);
        assertEquals(0, result.getCandidateYears());
        assertFalse(result.isMeetsRequirement());
        assertEquals(0.0, result.getScore());
    }

    @Test
    @DisplayName("Should pass when candidate experience equals requirement")
    void shouldPassWhenExperienceEqualsRequirement() {
        Resume resume = new Resume();
        resume.setExperiences(List.of(createExperience(5.0)));

        JobDescription jd = new JobDescription();
        jd.setRequiredExperience("5 years");

        ExperienceMatchResult result = experienceMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(5, result.getCandidateYears());
        assertEquals(5, result.getRequiredYears());
        assertTrue(result.isMeetsRequirement());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should pass and cap score at 100 when candidate experience exceeds requirement")
    void shouldPassWhenExperienceExceedsRequirement() {
        Resume resume = new Resume();
        resume.setExperiences(List.of(createExperience(8.0)));

        JobDescription jd = new JobDescription();
        jd.setRequiredExperience("5 years");

        ExperienceMatchResult result = experienceMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(8, result.getCandidateYears());
        assertTrue(result.isMeetsRequirement());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should fail when candidate experience is below requirement")
    void shouldFailWhenExperienceIsBelowRequirement() {
        Resume resume = new Resume();
        resume.setExperiences(List.of(createExperience(3.0)));

        JobDescription jd = new JobDescription();
        jd.setRequiredExperience("5 years");

        ExperienceMatchResult result = experienceMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(3, result.getCandidateYears());
        assertEquals(5, result.getRequiredYears());
        assertFalse(result.isMeetsRequirement());
        assertEquals(60.0, result.getScore());
    }

    @Test
    @DisplayName("Should pass with 100.0 score when no required experience is specified")
    void shouldPassWhenRequiredExperienceIsZero() {
        Resume resume = new Resume();
        resume.setExperiences(List.of(createExperience(2.0)));

        JobDescription jd = new JobDescription();
        jd.setRequiredExperience(null);

        ExperienceMatchResult result = experienceMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(2, result.getCandidateYears());
        assertEquals(0, result.getRequiredYears());
        assertTrue(result.isMeetsRequirement());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should calculate experience from start and end dates when yearsOfExperience field is missing")
    void shouldCalculateExperienceFromDates() {
        Resume resume = new Resume();
        ResumeExperience exp = new ResumeExperience();
        exp.setStartDate("Jan 2020");
        exp.setEndDate("Jan 2024");
        resume.setExperiences(List.of(exp));

        JobDescription jd = new JobDescription();
        jd.setRequiredExperience("4 years");

        ExperienceMatchResult result = experienceMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(4, result.getCandidateYears());
        assertTrue(result.isMeetsRequirement());
    }

    private ResumeExperience createExperience(double years) {
        ResumeExperience exp = new ResumeExperience();
        exp.setYearsOfExperience(years);
        return exp;
    }
}
