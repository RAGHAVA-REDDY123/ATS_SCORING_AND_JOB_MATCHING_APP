package com.Resume.ResumeAnalyzerApp.scoring;

import com.Resume.ResumeAnalyzerApp.cache.ATSCacheService;
import com.Resume.ResumeAnalyzerApp.matching.dto.*;
import com.Resume.ResumeAnalyzerApp.matching.service.JobMatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ATSScoringService {

    private final JobMatchingService jobMatchingService;

    public static final int SKILLS_WEIGHT = 35;
    public static final int EXPERIENCE_WEIGHT = 20;
    public static final int PROJECTS_WEIGHT = 15;
    public static final int EDUCATION_WEIGHT = 10;
    public static final int KEYWORDS_WEIGHT = 10;
    public static final int CERTIFICATIONS_WEIGHT = 5;
    public static final int ACHIEVEMENTS_WEIGHT = 5;

    @Cacheable(value = ATSCacheService.CACHE_NAME, key = "#resumeId + ':' + #jobDescriptionId", sync = true)
    public ATSScoreResult score(Long resumeId, Long jobDescriptionId) {
        if (resumeId == null || jobDescriptionId == null) {
            throw new IllegalArgumentException("Both 'resumeId' and 'jobDescriptionId' must be provided.");
        }
        log.info("ATS cache MISS: resumeId={} jobDescriptionId={}. Calculating ATS result...", resumeId, jobDescriptionId);
        JobMatchingResult result = jobMatchingService.match(resumeId, jobDescriptionId);
        ATSScoreResult scoreResult = score(result);
        log.info("ATS result calculated successfully: resumeId={} jobDescriptionId={} atsScore={}", resumeId, jobDescriptionId, scoreResult != null ? scoreResult.getAtsScore() : 0);
        return scoreResult;
    }

    public ATSScoreResult score(JobMatchingResult result) {
        if (result == null) {
            return ATSScoreResult.builder()
                    .atsScore(0)
                    .matchLevel(MatchLevel.LOW_MATCH)
                    .eligibility(EligibilityResult.builder().eligible(true).failures(Collections.emptyList()).build())
                    .summary(ATSRequirementSummary.builder().build())
                    .breakdown(ATSBreakdown.builder().build())
                    .gaps(ATSGapResult.builder().build())
                    .build();
        }

        // 1. Build Section Breakdowns
        SkillScoreBreakdown skillsBreakdown = buildSkillsBreakdown(result.getSkills());
        SoftSkillScoreBreakdown softSkillsBreakdown = buildSoftSkillsBreakdown(result.getSoftSkills());
        ExperienceScoreBreakdown experienceBreakdown = buildExperienceBreakdown(result.getExperience());
        ProjectScoreBreakdown projectBreakdown = buildProjectBreakdown(result.getProjects());
        EducationScoreBreakdown educationBreakdown = buildEducationBreakdown(result.getEducation());
        CertificationScoreBreakdown certBreakdown = buildCertificationBreakdown(result.getCertifications());
        KeywordScoreBreakdown keywordBreakdown = buildKeywordBreakdown(result.getKeywords());
        AchievementScoreBreakdown achievementBreakdown = buildAchievementBreakdown(result.getAchievements());

        // 2. Calculate Total Score with Dynamic Weight Redistribution for N/A Categories
        double totalWeightedScore = 0.0;
        int totalApplicableWeight = 0;

        boolean skillsApplicable = isSkillsApplicable(skillsBreakdown);
        if (skillsApplicable) {
            totalWeightedScore += skillsBreakdown.getWeightedScore();
            totalApplicableWeight += SKILLS_WEIGHT;
        }

        boolean expApplicable = isExperienceApplicable(experienceBreakdown);
        if (expApplicable) {
            totalWeightedScore += experienceBreakdown.getWeightedScore();
            totalApplicableWeight += EXPERIENCE_WEIGHT;
        }

        boolean projApplicable = isProjectApplicable(projectBreakdown);
        if (projApplicable) {
            totalWeightedScore += projectBreakdown.getWeightedScore();
            totalApplicableWeight += PROJECTS_WEIGHT;
        }

        boolean eduApplicable = isEducationApplicable(educationBreakdown);
        if (eduApplicable) {
            totalWeightedScore += educationBreakdown.getWeightedScore();
            totalApplicableWeight += EDUCATION_WEIGHT;
        }

        boolean kwApplicable = isKeywordApplicable(keywordBreakdown);
        if (kwApplicable) {
            totalWeightedScore += keywordBreakdown.getWeightedScore();
            totalApplicableWeight += KEYWORDS_WEIGHT;
        }

        boolean certApplicable = isCertificationApplicable(certBreakdown);
        if (certApplicable) {
            totalWeightedScore += certBreakdown.getWeightedScore();
            totalApplicableWeight += CERTIFICATIONS_WEIGHT;
        }

        boolean achApplicable = isAchievementApplicable(achievementBreakdown);
        if (achApplicable) {
            totalWeightedScore += achievementBreakdown.getWeightedScore();
            totalApplicableWeight += ACHIEVEMENTS_WEIGHT;
        }

        int finalAtsScore = 0;
        if (totalApplicableWeight > 0) {
            finalAtsScore = (int) Math.round((totalWeightedScore / totalApplicableWeight) * 100.0);
            finalAtsScore = Math.min(100, Math.max(0, finalAtsScore));
        }

        MatchLevel matchLevel = MatchLevel.fromScore(finalAtsScore);

        // 3. Build ATSBreakdown container
        ATSBreakdown breakdown = ATSBreakdown.builder()
                .skills(skillsBreakdown)
                .softSkills(softSkillsBreakdown)
                .experience(experienceBreakdown)
                .projects(projectBreakdown)
                .education(educationBreakdown)
                .certifications(certBreakdown)
                .keywords(keywordBreakdown)
                .achievements(achievementBreakdown)
                .build();

        // 4. Hard Eligibility Check
        EligibilityResult eligibility = evaluateEligibility(result);

        // 5. Build Summary Statistics
        ATSRequirementSummary summary = buildSummary(skillsBreakdown, softSkillsBreakdown, experienceBreakdown, educationBreakdown, certBreakdown, keywordBreakdown, achievementBreakdown);

        // 6. Generate Deterministic Gaps
        ATSGapResult gaps = generateGaps(skillsBreakdown, softSkillsBreakdown, experienceBreakdown, educationBreakdown, certBreakdown, keywordBreakdown, eligibility);

        return ATSScoreResult.builder()
                .atsScore(finalAtsScore)
                .matchLevel(matchLevel)
                .eligibility(eligibility)
                .summary(summary)
                .breakdown(breakdown)
                .gaps(gaps)
                .build();
    }

    private SkillScoreBreakdown buildSkillsBreakdown(SkillMatchResult res) {
        if (res == null) {
            return SkillScoreBreakdown.builder()
                    .score(0.0)
                    .weight(SKILLS_WEIGHT)
                    .weightedScore(0.0)
                    .matchedRequired(Collections.emptyList())
                    .missingRequired(Collections.emptyList())
                    .matchedPreferred(Collections.emptyList())
                    .missingPreferred(Collections.emptyList())
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * SKILLS_WEIGHT) / 100.0);
        return SkillScoreBreakdown.builder()
                .score(score)
                .weight(SKILLS_WEIGHT)
                .weightedScore(weighted)
                .matchedRequired(res.getMatchedRequired() != null ? res.getMatchedRequired() : Collections.emptyList())
                .missingRequired(res.getMissingRequired() != null ? res.getMissingRequired() : Collections.emptyList())
                .matchedPreferred(res.getMatchedPreferred() != null ? res.getMatchedPreferred() : Collections.emptyList())
                .missingPreferred(res.getMissingPreferred() != null ? res.getMissingPreferred() : Collections.emptyList())
                .build();
    }

    private SoftSkillScoreBreakdown buildSoftSkillsBreakdown(SoftSkillMatchResult res) {
        if (res == null) {
            return SoftSkillScoreBreakdown.builder()
                    .score(0.0)
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .build();
        }
        return SoftSkillScoreBreakdown.builder()
                .score(round1Decimal(res.getScore()))
                .matched(res.getMatched() != null ? res.getMatched() : Collections.emptyList())
                .missing(res.getMissing() != null ? res.getMissing() : Collections.emptyList())
                .build();
    }

    private ExperienceScoreBreakdown buildExperienceBreakdown(ExperienceMatchResult res) {
        if (res == null) {
            return ExperienceScoreBreakdown.builder()
                    .score(0.0)
                    .weight(EXPERIENCE_WEIGHT)
                    .weightedScore(0.0)
                    .candidateYears(0.0)
                    .requiredYears(0.0)
                    .meetsRequirement(true)
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * EXPERIENCE_WEIGHT) / 100.0);
        return ExperienceScoreBreakdown.builder()
                .score(score)
                .weight(EXPERIENCE_WEIGHT)
                .weightedScore(weighted)
                .candidateYears(res.getCandidateYears())
                .requiredYears(res.getRequiredYears())
                .meetsRequirement(res.isMeetsRequirement())
                .build();
    }

    private ProjectScoreBreakdown buildProjectBreakdown(ProjectMatchResult res) {
        if (res == null || res.getProjects() == null || res.getProjects().isEmpty()) {
            return ProjectScoreBreakdown.builder()
                    .score(0.0)
                    .weight(PROJECTS_WEIGHT)
                    .weightedScore(0.0)
                    .bestProject(null)
                    .build();
        }
        double score = round1Decimal(res.getOverallScore());
        double weighted = round1Decimal((score * PROJECTS_WEIGHT) / 100.0);
        IndividualProjectMatch topProj = res.getProjects().get(0);
        BestProjectMatch bestProject = BestProjectMatch.builder()
                .name(topProj.getName())
                .matchedTechnologies(topProj.getMatchedTechnologies() != null ? topProj.getMatchedTechnologies() : Collections.emptyList())
                .matchedFeatures(topProj.getMatchedFeatures() != null ? topProj.getMatchedFeatures() : Collections.emptyList())
                .matchedKeywords(topProj.getMatchedKeywords() != null ? topProj.getMatchedKeywords() : Collections.emptyList())
                .build();
        return ProjectScoreBreakdown.builder()
                .score(score)
                .weight(PROJECTS_WEIGHT)
                .weightedScore(weighted)
                .bestProject(bestProject)
                .build();
    }

    private EducationScoreBreakdown buildEducationBreakdown(EducationMatchResult res) {
        if (res == null) {
            return EducationScoreBreakdown.builder()
                    .score(0.0)
                    .weight(EDUCATION_WEIGHT)
                    .weightedScore(0.0)
                    .degreeMatched(true)
                    .fieldMatched(true)
                    .instituteMatched(true)
                    .requiredDegree(null)
                    .candidateDegree(null)
                    .requiredField(null)
                    .candidateField(null)
                    .meetsRequirement(true)
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * EDUCATION_WEIGHT) / 100.0);
        return EducationScoreBreakdown.builder()
                .score(score)
                .weight(EDUCATION_WEIGHT)
                .weightedScore(weighted)
                .degreeMatched(res.isDegreeMatched())
                .fieldMatched(res.isFieldMatched())
                .instituteMatched(res.isInstituteMatched())
                .requiredDegree(res.getRequiredDegree())
                .candidateDegree(res.getCandidateDegree())
                .requiredField(res.getRequiredField())
                .candidateField(res.getCandidateField())
                .meetsRequirement(res.isMeetsRequirement())
                .build();
    }

    private CertificationScoreBreakdown buildCertificationBreakdown(CertificationMatchResult res) {
        if (res == null) {
            return CertificationScoreBreakdown.builder()
                    .score(0.0)
                    .weight(CERTIFICATIONS_WEIGHT)
                    .weightedScore(0.0)
                    .matched(Collections.emptyList())
                    .missingRequired(Collections.emptyList())
                    .missingPreferred(Collections.emptyList())
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * CERTIFICATIONS_WEIGHT) / 100.0);
        return CertificationScoreBreakdown.builder()
                .score(score)
                .weight(CERTIFICATIONS_WEIGHT)
                .weightedScore(weighted)
                .matched(res.getMatched() != null ? res.getMatched() : Collections.emptyList())
                .missingRequired(res.getMissingRequired() != null ? res.getMissingRequired() : Collections.emptyList())
                .missingPreferred(res.getMissingPreferred() != null ? res.getMissingPreferred() : Collections.emptyList())
                .build();
    }

    private KeywordScoreBreakdown buildKeywordBreakdown(KeywordMatchResult res) {
        if (res == null) {
            return KeywordScoreBreakdown.builder()
                    .score(0.0)
                    .weight(KEYWORDS_WEIGHT)
                    .weightedScore(0.0)
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * KEYWORDS_WEIGHT) / 100.0);
        return KeywordScoreBreakdown.builder()
                .score(score)
                .weight(KEYWORDS_WEIGHT)
                .weightedScore(weighted)
                .matched(res.getMatched() != null ? res.getMatched() : Collections.emptyList())
                .missing(res.getMissing() != null ? res.getMissing() : Collections.emptyList())
                .build();
    }

    private AchievementScoreBreakdown buildAchievementBreakdown(AchievementMatchResult res) {
        if (res == null) {
            return AchievementScoreBreakdown.builder()
                    .score(0.0)
                    .weight(ACHIEVEMENTS_WEIGHT)
                    .weightedScore(0.0)
                    .matched(Collections.emptyList())
                    .build();
        }
        double score = round1Decimal(res.getScore());
        double weighted = round1Decimal((score * ACHIEVEMENTS_WEIGHT) / 100.0);
        return AchievementScoreBreakdown.builder()
                .score(score)
                .weight(ACHIEVEMENTS_WEIGHT)
                .weightedScore(weighted)
                .matched(res.getMatched() != null ? res.getMatched() : Collections.emptyList())
                .build();
    }

    private boolean isSkillsApplicable(SkillScoreBreakdown b) {
        if (b == null) return false;
        return !b.getMatchedRequired().isEmpty() || !b.getMissingRequired().isEmpty()
                || !b.getMatchedPreferred().isEmpty() || !b.getMissingPreferred().isEmpty();
    }

    private boolean isExperienceApplicable(ExperienceScoreBreakdown b) {
        if (b == null) return false;
        return b.getRequiredYears() > 0 || b.getCandidateYears() > 0;
    }

    private boolean isProjectApplicable(ProjectScoreBreakdown b) {
        if (b == null) return false;
        return b.getBestProject() != null;
    }

    private boolean isEducationApplicable(EducationScoreBreakdown b) {
        if (b == null) return false;
        return (b.getRequiredDegree() != null && !b.getRequiredDegree().isBlank())
                || (b.getRequiredField() != null && !b.getRequiredField().isBlank());
    }

    private boolean isKeywordApplicable(KeywordScoreBreakdown b) {
        if (b == null) return false;
        return !b.getMatched().isEmpty() || !b.getMissing().isEmpty();
    }

    private boolean isCertificationApplicable(CertificationScoreBreakdown b) {
        if (b == null) return false;
        return !b.getMatched().isEmpty() || !b.getMissingRequired().isEmpty() || !b.getMissingPreferred().isEmpty();
    }

    private boolean isAchievementApplicable(AchievementScoreBreakdown b) {
        if (b == null) return false;
        return !b.getMatched().isEmpty();
    }

    private EligibilityResult evaluateEligibility(JobMatchingResult result) {
        List<EligibilityFailure> failures = new ArrayList<>();

        if (result != null) {
            // 1. Mandatory Experience Check
            if (result.getExperience() != null) {
                ExperienceMatchResult exp = result.getExperience();
                if (exp.getRequiredYears() > 0 && !exp.isMeetsRequirement()) {
                    failures.add(EligibilityFailure.builder()
                            .category("EXPERIENCE")
                            .required(exp.getRequiredYears() + " years")
                            .candidate(exp.getCandidateYears() + " years")
                            .reason("Candidate does not meet mandatory experience requirement.")
                            .build());
                }
            }

            // 2. Mandatory Education Check
            if (result.getEducation() != null) {
                EducationMatchResult edu = result.getEducation();
                if (edu.getRequiredDegree() != null && !edu.getRequiredDegree().isBlank() && !edu.isDegreeMatched()) {
                    failures.add(EligibilityFailure.builder()
                            .category("EDUCATION")
                            .required(edu.getRequiredDegree())
                            .candidate(edu.getCandidateDegree() != null ? edu.getCandidateDegree() : "None")
                            .reason("Candidate does not meet mandatory degree requirement.")
                            .build());
                }
                if (edu.getRequiredField() != null && !edu.getRequiredField().isBlank() && !edu.isFieldMatched()) {
                    failures.add(EligibilityFailure.builder()
                            .category("EDUCATION")
                            .required(edu.getRequiredField())
                            .candidate(edu.getCandidateField() != null ? edu.getCandidateField() : "None")
                            .reason("Candidate does not meet mandatory field of study requirement.")
                            .build());
                }
            }

            // 3. Mandatory Certifications Check
            if (result.getCertifications() != null && result.getCertifications().getMissingRequired() != null) {
                for (String cert : result.getCertifications().getMissingRequired()) {
                    failures.add(EligibilityFailure.builder()
                            .category("CERTIFICATION")
                            .required(cert)
                            .candidate("None")
                            .reason("Candidate does not possess mandatory certification.")
                            .build());
                }
            }
        }

        return EligibilityResult.builder()
                .eligible(failures.isEmpty())
                .failures(failures)
                .build();
    }

    private ATSRequirementSummary buildSummary(SkillScoreBreakdown skills,
                                                SoftSkillScoreBreakdown softSkills,
                                                ExperienceScoreBreakdown exp,
                                                EducationScoreBreakdown edu,
                                                CertificationScoreBreakdown certs,
                                                KeywordScoreBreakdown keywords,
                                                AchievementScoreBreakdown achievements) {
        int matchedReq = 0;
        int missingReq = 0;
        int missingPref = 0;

        // Skills
        if (skills != null) {
            matchedReq += skills.getMatchedRequired().size() + skills.getMatchedPreferred().size();
            missingReq += skills.getMissingRequired().size();
            missingPref += skills.getMissingPreferred().size();
        }
        // Soft skills
        if (softSkills != null) {
            matchedReq += softSkills.getMatched().size();
            missingPref += softSkills.getMissing().size();
        }
        // Experience
        if (exp != null && exp.getRequiredYears() > 0) {
            if (exp.isMeetsRequirement()) {
                matchedReq++;
            } else {
                missingReq++;
            }
        }
        // Education
        if (edu != null) {
            if (edu.getRequiredDegree() != null && !edu.getRequiredDegree().isBlank()) {
                if (edu.isDegreeMatched()) matchedReq++; else missingReq++;
            }
            if (edu.getRequiredField() != null && !edu.getRequiredField().isBlank()) {
                if (edu.isFieldMatched()) matchedReq++; else missingReq++;
            }
        }
        // Certifications
        if (certs != null) {
            matchedReq += certs.getMatched().size();
            missingReq += certs.getMissingRequired().size();
            missingPref += certs.getMissingPreferred().size();
        }
        // Keywords
        if (keywords != null) {
            matchedReq += keywords.getMatched().size();
            missingPref += keywords.getMissing().size();
        }
        // Achievements
        if (achievements != null) {
            matchedReq += achievements.getMatched().size();
        }

        int total = matchedReq + missingReq + missingPref;

        return ATSRequirementSummary.builder()
                .matchedRequirements(matchedReq)
                .totalRequirements(total)
                .missingRequiredRequirements(missingReq)
                .missingPreferredRequirements(missingPref)
                .build();
    }

    private ATSGapResult generateGaps(SkillScoreBreakdown skills,
                                     SoftSkillScoreBreakdown softSkills,
                                     ExperienceScoreBreakdown exp,
                                     EducationScoreBreakdown edu,
                                     CertificationScoreBreakdown certs,
                                     KeywordScoreBreakdown keywords,
                                     EligibilityResult eligibility) {
        List<GapItem> critical = new ArrayList<>();
        List<GapItem> recommended = new ArrayList<>();

        // Critical Gaps: missing required skills
        if (skills != null && skills.getMissingRequired() != null) {
            for (String s : skills.getMissingRequired()) {
                critical.add(GapItem.builder()
                        .category("SKILL")
                        .name(s)
                        .reason("Required skill is missing.")
                        .build());
            }
        }

        // Critical Gaps: eligibility failures (Experience, Education, Certification)
        if (eligibility != null && eligibility.getFailures() != null) {
            for (EligibilityFailure f : eligibility.getFailures()) {
                // Avoid duplicating missing required skills if categorized as skill
                if (!"SKILL".equalsIgnoreCase(f.getCategory())) {
                    critical.add(GapItem.builder()
                            .category(f.getCategory())
                            .name(f.getRequired())
                            .reason(f.getReason())
                            .build());
                }
            }
        }

        // Recommended Gaps: missing preferred skills
        if (skills != null && skills.getMissingPreferred() != null) {
            for (String s : skills.getMissingPreferred()) {
                recommended.add(GapItem.builder()
                        .category("SKILL")
                        .name(s)
                        .reason("Preferred skill is missing.")
                        .build());
            }
        }

        // Recommended Gaps: missing preferred certifications
        if (certs != null && certs.getMissingPreferred() != null) {
            for (String c : certs.getMissingPreferred()) {
                recommended.add(GapItem.builder()
                        .category("CERTIFICATION")
                        .name(c)
                        .reason("Preferred certification is missing.")
                        .build());
            }
        }

        // Recommended Gaps: missing soft skills
        if (softSkills != null && softSkills.getMissing() != null) {
            for (String ss : softSkills.getMissing()) {
                recommended.add(GapItem.builder()
                        .category("SOFT_SKILL")
                        .name(ss)
                        .reason("Soft skill is missing.")
                        .build());
            }
        }

        // Recommended Gaps: missing keywords
        if (keywords != null && keywords.getMissing() != null) {
            for (String kw : keywords.getMissing()) {
                recommended.add(GapItem.builder()
                        .category("KEYWORD")
                        .name(kw)
                        .reason("Keyword is missing.")
                        .build());
            }
        }

        return ATSGapResult.builder()
                .critical(critical)
                .recommended(recommended)
                .build();
    }

    private double round1Decimal(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
