package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.matching.dto.EducationMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeEducation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EducationMatcherTest {

    private EducationMatcher educationMatcher;

    @BeforeEach
    void setUp() {
        educationMatcher = new EducationMatcher();
    }

    @Test
    @DisplayName("Should return default result when inputs are null")
    void shouldReturnDefaultResultWhenInputsAreNull() {
        EducationMatchResult result = educationMatcher.match(null, null);
        assertNotNull(result);
        assertFalse(result.isDegreeMatched());
        assertFalse(result.isFieldMatched());
        assertEquals(0.0, result.getScore());
    }

    @Test
    @DisplayName("Should match exact degree and field requirement")
    void shouldMatchExactDegreeAndField() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Bachelor of Technology", "Computer Science", "IIT Bombay")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Bachelor");
        jd.setRequiredField("Computer Science");

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.isDegreeMatched());
        assertTrue(result.isFieldMatched());
        assertTrue(result.isMeetsRequirement());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should pass degree check when candidate holds a higher equivalent degree (Master >= Bachelor)")
    void shouldMatchEquivalentDegree() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Master of Technology", "Computer Science", "IIT Delhi")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Bachelor");
        jd.setRequiredField("Computer Science");

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.isDegreeMatched());
        assertTrue(result.isMeetsRequirement());
    }

    @Test
    @DisplayName("Should fail when candidate degree level is lower than required (Bachelor < Master)")
    void shouldFailWhenDegreeLevelIsLower() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Bachelor of Science", "Computer Science", "State University")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Master");
        jd.setRequiredField("Computer Science");

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertFalse(result.isDegreeMatched());
        assertFalse(result.isMeetsRequirement());
    }

    @Test
    @DisplayName("Should match equivalent field discipline (Computer Engineering matches Software Engineering)")
    void shouldMatchFieldDiscipline() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Bachelor", "Software Engineering", "NIT Trichy")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Bachelor");
        jd.setRequiredField("Computer Science");

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.isFieldMatched());
        assertTrue(result.isMeetsRequirement());
    }

    @Test
    @DisplayName("Should match preferred institute group like IIT")
    void shouldMatchPreferredInstituteGroup() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Bachelor", "Computer Science", "Indian Institute of Technology Bombay")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Bachelor");
        jd.setRequiredField("Computer Science");
        jd.setPreferredInstituteGroups(List.of("IIT"));

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.isInstituteMatched());
        assertEquals("IIT", result.getMatchedInstituteGroup());
        assertEquals(100.0, result.getScore());
    }

    @Test
    @DisplayName("Should default instituteMatched to true when no institute preferences exist")
    void shouldHandleNoInstituteRestriction() {
        Resume resume = new Resume();
        resume.setEducation(List.of(createEducation("Bachelor", "Computer Science", "ABC University")));

        JobDescription jd = new JobDescription();
        jd.setRequiredDegree("Bachelor");
        jd.setRequiredField("Computer Science");
        jd.setPreferredInstituteGroups(Collections.emptyList());

        EducationMatchResult result = educationMatcher.match(resume, jd);

        assertNotNull(result);
        assertTrue(result.isInstituteMatched());
        assertEquals(100.0, result.getScore());
    }

    private ResumeEducation createEducation(String degree, String field, String institution) {
        ResumeEducation edu = new ResumeEducation();
        edu.setDegree(degree);
        edu.setNormalizedDegree(degree);
        edu.setFieldOfStudy(field);
        edu.setInstitution(institution);
        edu.setNormalizedInstitution(institution);
        return edu;
    }
}
