package com.Resume.ResumeAnalyzerApp.gapanalysis.service;

import com.Resume.ResumeAnalyzerApp.gapanalysis.dto.*;
import com.Resume.ResumeAnalyzerApp.matching.dto.*;
import com.Resume.ResumeAnalyzerApp.scoring.ATSScoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SkillGapAnalysisServiceTest {

    @Mock
    private ATSScoringService atsScoringService;

    private SkillGapAnalysisService gapAnalysisService;

    @BeforeEach
    void setUp() {
        gapAnalysisService = new SkillGapAnalysisService(atsScoringService);
    }

    @Test
    @DisplayName("Should extract critical skill gaps for missing required skills")
    void shouldExtractCriticalSkillGaps() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .skills(SkillScoreBreakdown.builder()
                        .missingRequired(List.of("Kubernetes"))
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(70)
                .matchLevel(MatchLevel.MODERATE_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(1, response.getSkillGaps().size());
        GapDetail gap = response.getSkillGaps().get(0);
        assertEquals("Kubernetes", gap.getName());
        assertEquals(GapPriority.CRITICAL, gap.getPriority());
        assertEquals(RequirementType.REQUIRED, gap.getRequirementType());
        assertEquals(GapStatus.MISSING, gap.getStatus());
    }

    @Test
    @DisplayName("Should extract recommended skill gaps for missing preferred skills")
    void shouldExtractRecommendedSkillGaps() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .skills(SkillScoreBreakdown.builder()
                        .missingPreferred(List.of("GraphQL"))
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(85)
                .matchLevel(MatchLevel.STRONG_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(1, response.getSkillGaps().size());
        GapDetail gap = response.getSkillGaps().get(0);
        assertEquals("GraphQL", gap.getName());
        assertEquals(GapPriority.MEDIUM, gap.getPriority());
        assertEquals(RequirementType.PREFERRED, gap.getRequirementType());
    }

    @Test
    @DisplayName("Should mark mandatory experience gap as critical when requirement is not met")
    void shouldMarkMandatoryExperienceGapAsCritical() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .experience(ExperienceScoreBreakdown.builder()
                        .requiredYears(5.0)
                        .candidateYears(2.0)
                        .meetsRequirement(false)
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(60)
                .matchLevel(MatchLevel.MODERATE_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(1, response.getExperienceGaps().size());
        GapDetail gap = response.getExperienceGaps().get(0);
        assertEquals("EXPERIENCE", gap.getCategory());
        assertEquals(GapPriority.CRITICAL, gap.getPriority());
        assertEquals(GapStatus.REQUIREMENT_NOT_MET, gap.getStatus());
    }

    @Test
    @DisplayName("Should mark mandatory degree gap as critical when degree does not match")
    void shouldMarkMandatoryEducationGapAsCritical() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .education(EducationScoreBreakdown.builder()
                        .requiredDegree("Master")
                        .candidateDegree("Bachelor")
                        .degreeMatched(false)
                        .fieldMatched(true)
                        .meetsRequirement(false)
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(55)
                .matchLevel(MatchLevel.WEAK_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(1, response.getEducationGaps().size());
        GapDetail gap = response.getEducationGaps().get(0);
        assertEquals("EDUCATION", gap.getCategory());
        assertEquals(GapPriority.CRITICAL, gap.getPriority());
    }

    @Test
    @DisplayName("Should detect weak project evidence when skill is present on resume but missing in best project")
    void shouldExtractProjectEvidenceGaps() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .skills(SkillScoreBreakdown.builder()
                        .matchedRequired(List.of("Docker"))
                        .build())
                .projects(ProjectScoreBreakdown.builder()
                        .bestProject(BestProjectMatch.builder()
                                .name("Spring Boot REST Service")
                                .matchedTechnologies(List.of("Java", "Spring Boot"))
                                .build())
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(80)
                .matchLevel(MatchLevel.STRONG_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(1, response.getProjectEvidenceGaps().size());
        GapDetail gap = response.getProjectEvidenceGaps().get(0);
        assertEquals("Docker", gap.getName());
        assertEquals(GapPriority.HIGH, gap.getPriority());
        assertEquals(GapStatus.WEAK_EVIDENCE, gap.getStatus());
    }

    @Test
    @DisplayName("Should generate zero gaps when candidate meets all requirements")
    void shouldGenerateZeroGapsWhenFullyQualified() {
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .skills(SkillScoreBreakdown.builder()
                        .matchedRequired(List.of("Java"))
                        .missingRequired(Collections.emptyList())
                        .missingPreferred(Collections.emptyList())
                        .build())
                .experience(ExperienceScoreBreakdown.builder()
                        .requiredYears(3.0)
                        .candidateYears(5.0)
                        .meetsRequirement(true)
                        .build())
                .build();

        ATSScoreResult scoreResult = ATSScoreResult.builder()
                .atsScore(100)
                .matchLevel(MatchLevel.EXCELLENT_MATCH)
                .breakdown(breakdown)
                .build();

        SkillGapAnalysisResponse response = gapAnalysisService.analyze(1L, 2L, scoreResult);

        assertNotNull(response);
        assertEquals(0, response.getSummary().getTotalGaps());
        assertTrue(response.getTopPriorities().isEmpty());
    }
}
