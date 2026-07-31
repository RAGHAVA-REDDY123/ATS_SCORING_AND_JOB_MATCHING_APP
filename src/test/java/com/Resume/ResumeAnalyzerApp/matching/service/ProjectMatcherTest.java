package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobTechnology;
import com.Resume.ResumeAnalyzerApp.matching.dto.ProjectMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectMatcherTest {

    private ProjectMatcher projectMatcher;

    @BeforeEach
    void setUp() {
        ProjectTechnologyMatcher techMatcher = new ProjectTechnologyMatcher();
        ProjectFeatureMatcher featureMatcher = new ProjectFeatureMatcher();
        ProjectKeywordMatcher keywordMatcher = new ProjectKeywordMatcher();
        projectMatcher = new ProjectMatcher(techMatcher, featureMatcher, keywordMatcher);
    }

    @Test
    @DisplayName("Should return default empty result when inputs are null")
    void shouldReturnDefaultWhenInputsAreNull() {
        ProjectMatchResult result = projectMatcher.match(null, null);
        assertNotNull(result);
        assertEquals(0.0, result.getOverallScore());
        assertEquals("None", result.getBestProject());
        assertTrue(result.getProjects().isEmpty());
    }

    @Test
    @DisplayName("Should return 0.0 score when candidate has no projects")
    void shouldReturnDefaultWhenCandidateHasNoProjects() {
        Resume resume = new Resume();
        resume.setProjects(Collections.emptyList());

        JobDescription jd = new JobDescription();
        JobTechnology tech = new JobTechnology();
        tech.setName("Java");
        jd.setTechnologies(List.of(tech));

        ProjectMatchResult result = projectMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals(0.0, result.getOverallScore());
        assertEquals("None", result.getBestProject());
    }

    @Test
    @DisplayName("Should match technologies in project and calculate project score")
    void shouldMatchTechnologyInProject() {
        Resume resume = new Resume();
        ResumeProject proj = new ResumeProject();
        proj.setName("ATS Resume Analyzer");
        proj.setTechnologies(List.of("Java", "Spring Boot", "Redis"));
        resume.setProjects(List.of(proj));

        JobDescription jd = new JobDescription();
        JobTechnology t1 = new JobTechnology();
        t1.setName("Java");
        JobTechnology t2 = new JobTechnology();
        t2.setName("Spring Boot");
        jd.setTechnologies(List.of(t1, t2));

        ProjectMatchResult result = projectMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals("ATS Resume Analyzer", result.getBestProject());
        assertEquals(100.0, result.getOverallScore());
        assertEquals(1, result.getProjects().size());
        assertEquals(2, result.getProjects().get(0).getMatchedTechnologies().size());
    }

    @Test
    @DisplayName("Should select the highest scoring project as bestProject when multiple projects exist")
    void shouldSelectBestMatchingProject() {
        Resume resume = new Resume();

        ResumeProject proj1 = new ResumeProject();
        proj1.setName("Unrelated Python Script");
        proj1.setTechnologies(List.of("Python", "Flask"));

        ResumeProject proj2 = new ResumeProject();
        proj2.setName("E-Commerce Backend");
        proj2.setTechnologies(List.of("Java", "Spring Boot"));

        resume.setProjects(List.of(proj1, proj2));

        JobDescription jd = new JobDescription();
        JobTechnology t1 = new JobTechnology();
        t1.setName("Java");
        JobTechnology t2 = new JobTechnology();
        t2.setName("Spring Boot");
        jd.setTechnologies(List.of(t1, t2));

        ProjectMatchResult result = projectMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals("E-Commerce Backend", result.getBestProject());
        assertEquals(100.0, result.getOverallScore());
    }

    @Test
    @DisplayName("Should yield 0.0 score for project with unrelated technologies")
    void shouldHandleUnrelatedProject() {
        Resume resume = new Resume();
        ResumeProject proj = new ResumeProject();
        proj.setName("C++ Game Engine");
        proj.setTechnologies(List.of("C++", "OpenGL"));
        resume.setProjects(List.of(proj));

        JobDescription jd = new JobDescription();
        JobTechnology t1 = new JobTechnology();
        t1.setName("Java");
        jd.setTechnologies(List.of(t1));

        ProjectMatchResult result = projectMatcher.match(resume, jd);

        assertNotNull(result);
        assertEquals("C++ Game Engine", result.getBestProject());
        assertEquals(0.0, result.getOverallScore());
    }
}
