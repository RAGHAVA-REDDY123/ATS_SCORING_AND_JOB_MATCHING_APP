package com.Resume.ResumeAnalyzerApp.scoring;

import com.Resume.ResumeAnalyzerApp.matching.dto.*;
import com.Resume.ResumeAnalyzerApp.matching.service.JobMatchingService;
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
class ATSScoringServiceTest {

    @Mock
    private JobMatchingService jobMatchingService;

    private ATSScoringService atsScoringService;

    @BeforeEach
    void setUp() {
        atsScoringService = new ATSScoringService(jobMatchingService);
    }

    @Test
    @DisplayName("Should return 0 score and LOW_MATCH when JobMatchingResult is null")
    void shouldReturnZeroScoreAndLowMatchWhenResultIsNull() {
        ATSScoreResult result = atsScoringService.score((JobMatchingResult) null);

        assertNotNull(result);
        assertEquals(0, result.getAtsScore());
        assertEquals(MatchLevel.LOW_MATCH, result.getMatchLevel());
        assertTrue(result.getEligibility().isEligible());
    }

    @Test
    @DisplayName("Should calculate 100 score and EXCELLENT_MATCH for fully matching candidate")
    void shouldCalculateWeightedScoreCorrectly() {
        JobMatchingResult matchResult = JobMatchingResult.builder()
                .skills(SkillMatchResult.builder()
                        .score(100.0)
                        .matchedRequired(List.of("Java"))
                        .missingRequired(Collections.emptyList())
                        .matchedPreferred(List.of("Redis"))
                        .missingPreferred(Collections.emptyList())
                        .build())
                .experience(ExperienceMatchResult.builder()
                        .score(100.0)
                        .candidateYears(5)
                        .requiredYears(5)
                        .meetsRequirement(true)
                        .build())
                .build();

        ATSScoreResult result = atsScoringService.score(matchResult);

        assertNotNull(result);
        assertEquals(100, result.getAtsScore());
        assertEquals(MatchLevel.EXCELLENT_MATCH, result.getMatchLevel());
        assertTrue(result.getEligibility().isEligible());
    }

    @Test
    @DisplayName("Should mark candidate as ineligible when experience requirement fails")
    void shouldMarkIneligibleWhenExperienceRequirementFails() {
        JobMatchingResult matchResult = JobMatchingResult.builder()
                .skills(SkillMatchResult.builder()
                        .score(100.0)
                        .matchedRequired(List.of("Java"))
                        .missingRequired(Collections.emptyList())
                        .build())
                .experience(ExperienceMatchResult.builder()
                        .score(40.0)
                        .candidateYears(2)
                        .requiredYears(5)
                        .meetsRequirement(false)
                        .build())
                .build();

        ATSScoreResult result = atsScoringService.score(matchResult);

        assertNotNull(result);
        assertFalse(result.getEligibility().isEligible());
        assertEquals(1, result.getEligibility().getFailures().size());
        assertEquals("EXPERIENCE", result.getEligibility().getFailures().get(0).getCategory());
    }

    @Test
    @DisplayName("Should mark candidate as ineligible when mandatory degree requirement fails")
    void shouldMarkIneligibleWhenEducationRequirementFails() {
        JobMatchingResult matchResult = JobMatchingResult.builder()
                .education(EducationMatchResult.builder()
                        .score(0.0)
                        .degreeMatched(false)
                        .fieldMatched(true)
                        .requiredDegree("Master")
                        .candidateDegree("Bachelor")
                        .build())
                .build();

        ATSScoreResult result = atsScoringService.score(matchResult);

        assertNotNull(result);
        assertFalse(result.getEligibility().isEligible());
        assertEquals(1, result.getEligibility().getFailures().size());
        assertEquals("EDUCATION", result.getEligibility().getFailures().get(0).getCategory());
    }

    @Test
    @DisplayName("Should generate critical gap when required skill is missing")
    void shouldGenerateCriticalGapForMissingRequiredSkill() {
        JobMatchingResult matchResult = JobMatchingResult.builder()
                .skills(SkillMatchResult.builder()
                        .score(50.0)
                        .matchedRequired(List.of("Java"))
                        .missingRequired(List.of("Docker"))
                        .build())
                .build();

        ATSScoreResult result = atsScoringService.score(matchResult);

        assertNotNull(result);
        assertNotNull(result.getGaps());
        assertEquals(1, result.getGaps().getCritical().size());
        assertEquals("Docker", result.getGaps().getCritical().get(0).getName());
    }

    @Test
    @DisplayName("Should generate recommended gap when preferred skill is missing")
    void shouldGenerateRecommendedGapForMissingPreferredSkill() {
        JobMatchingResult matchResult = JobMatchingResult.builder()
                .skills(SkillMatchResult.builder()
                        .score(75.0)
                        .matchedRequired(List.of("Java"))
                        .missingRequired(Collections.emptyList())
                        .matchedPreferred(Collections.emptyList())
                        .missingPreferred(List.of("Kubernetes"))
                        .build())
                .build();

        ATSScoreResult result = atsScoringService.score(matchResult);

        assertNotNull(result);
        assertNotNull(result.getGaps());
        assertEquals(1, result.getGaps().getRecommended().size());
        assertEquals("Kubernetes", result.getGaps().getRecommended().get(0).getName());
    }
}
