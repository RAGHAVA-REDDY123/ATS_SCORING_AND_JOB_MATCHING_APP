package com.Resume.ResumeAnalyzerApp.gapanalysis.service;

import com.Resume.ResumeAnalyzerApp.gapanalysis.dto.*;
import com.Resume.ResumeAnalyzerApp.matching.dto.*;
import com.Resume.ResumeAnalyzerApp.scoring.ATSScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillGapAnalysisService {

    private final ATSScoringService atsScoringService;

    public SkillGapAnalysisResponse analyze(Long resumeId, Long jobId) {
        ATSScoreResult scoreResult = atsScoringService.score(resumeId, jobId);
        return analyze(resumeId, jobId, scoreResult);
    }

    public SkillGapAnalysisResponse analyze(Long resumeId, Long jobId, ATSScoreResult scoreResult) {
        if (scoreResult == null) {
            return SkillGapAnalysisResponse.builder()
                    .resumeId(resumeId)
                    .jobId(jobId)
                    .atsScore(0)
                    .matchLevel(MatchLevel.LOW_MATCH)
                    .summary(GapSummary.builder().build())
                    .topPriorities(Collections.emptyList())
                    .skillGaps(Collections.emptyList())
                    .projectEvidenceGaps(Collections.emptyList())
                    .experienceGaps(Collections.emptyList())
                    .educationGaps(Collections.emptyList())
                    .certificationGaps(Collections.emptyList())
                    .softSkillGaps(Collections.emptyList())
                    .build();
        }

        ATSBreakdown breakdown = scoreResult.getBreakdown() != null ? scoreResult.getBreakdown() : new ATSBreakdown();

        List<GapDetail> skillGaps = extractSkillGaps(breakdown.getSkills());
        List<GapDetail> projectEvidenceGaps = extractProjectEvidenceGaps(breakdown.getSkills(), breakdown.getProjects());
        List<GapDetail> experienceGaps = extractExperienceGaps(breakdown.getExperience());
        List<GapDetail> educationGaps = extractEducationGaps(breakdown.getEducation());
        List<GapDetail> certificationGaps = extractCertificationGaps(breakdown.getCertifications());
        List<GapDetail> softSkillGaps = extractSoftSkillGaps(breakdown.getSoftSkills());

        List<GapDetail> allGaps = new ArrayList<>();
        allGaps.addAll(experienceGaps);
        allGaps.addAll(educationGaps);
        allGaps.addAll(skillGaps);
        allGaps.addAll(certificationGaps);
        allGaps.addAll(projectEvidenceGaps);
        allGaps.addAll(softSkillGaps);

        // Sort for top priorities
        List<GapDetail> sortedGaps = new ArrayList<>(allGaps);
        sortedGaps.sort((g1, g2) -> {
            int priorityCompare = Integer.compare(g1.getPriority().ordinal(), g2.getPriority().ordinal());
            if (priorityCompare != 0) return priorityCompare;
            return Integer.compare(g1.getRequirementType().ordinal(), g2.getRequirementType().ordinal());
        });

        List<GapDetail> topPriorities = sortedGaps.subList(0, Math.min(5, sortedGaps.size()));

        // Summary counts
        int total = allGaps.size();
        int critical = (int) allGaps.stream().filter(g -> g.getPriority() == GapPriority.CRITICAL).count();
        int high = (int) allGaps.stream().filter(g -> g.getPriority() == GapPriority.HIGH).count();
        int medium = (int) allGaps.stream().filter(g -> g.getPriority() == GapPriority.MEDIUM).count();
        int low = (int) allGaps.stream().filter(g -> g.getPriority() == GapPriority.LOW).count();

        GapSummary summary = GapSummary.builder()
                .totalGaps(total)
                .criticalGaps(critical)
                .highPriorityGaps(high)
                .mediumPriorityGaps(medium)
                .lowPriorityGaps(low)
                .build();

        return SkillGapAnalysisResponse.builder()
                .resumeId(resumeId)
                .jobId(jobId)
                .atsScore(scoreResult.getAtsScore())
                .matchLevel(scoreResult.getMatchLevel())
                .summary(summary)
                .topPriorities(topPriorities)
                .skillGaps(skillGaps)
                .projectEvidenceGaps(projectEvidenceGaps)
                .experienceGaps(experienceGaps)
                .educationGaps(educationGaps)
                .certificationGaps(certificationGaps)
                .softSkillGaps(softSkillGaps)
                .build();
    }

    private List<GapDetail> extractSkillGaps(SkillScoreBreakdown skills) {
        if (skills == null) return Collections.emptyList();
        List<GapDetail> gaps = new ArrayList<>();

        if (skills.getMissingRequired() != null) {
            for (String name : skills.getMissingRequired()) {
                if (name == null || name.isBlank()) continue;
                gaps.add(GapDetail.builder()
                        .category("SKILL")
                        .name(name.trim())
                        .priority(GapPriority.CRITICAL)
                        .requirementType(RequirementType.REQUIRED)
                        .status(GapStatus.MISSING)
                        .reason(name.trim() + " is a required skill for this role.")
                        .build());
            }
        }

        if (skills.getMissingPreferred() != null) {
            for (String name : skills.getMissingPreferred()) {
                if (name == null || name.isBlank()) continue;
                gaps.add(GapDetail.builder()
                        .category("SKILL")
                        .name(name.trim())
                        .priority(GapPriority.MEDIUM)
                        .requirementType(RequirementType.PREFERRED)
                        .status(GapStatus.MISSING)
                        .reason(name.trim() + " is a preferred skill for this role.")
                        .build());
            }
        }

        return gaps;
    }

    private List<GapDetail> extractProjectEvidenceGaps(SkillScoreBreakdown skills, ProjectScoreBreakdown projects) {
        if (skills == null || projects == null || projects.getBestProject() == null) {
            return Collections.emptyList();
        }

        BestProjectMatch bestProject = projects.getBestProject();
        Set<String> matchedProjectTechs = (bestProject.getMatchedTechnologies() != null)
                ? bestProject.getMatchedTechnologies().stream().map(s -> s.trim().toLowerCase()).collect(Collectors.toSet())
                : Collections.emptySet();

        List<GapDetail> gaps = new ArrayList<>();

        if (skills.getMatchedRequired() != null) {
            for (String name : skills.getMatchedRequired()) {
                if (name == null || name.isBlank()) continue;
                if (!matchedProjectTechs.contains(name.trim().toLowerCase())) {
                    gaps.add(GapDetail.builder()
                            .category("PROJECT_EVIDENCE")
                            .name(name.trim())
                            .priority(GapPriority.HIGH)
                            .requirementType(RequirementType.REQUIRED)
                            .status(GapStatus.WEAK_EVIDENCE)
                            .reason(name.trim() + " is present in the candidate's skills but is not demonstrated in the most relevant project.")
                            .build());
                }
            }
        }

        if (skills.getMatchedPreferred() != null) {
            for (String name : skills.getMatchedPreferred()) {
                if (name == null || name.isBlank()) continue;
                if (!matchedProjectTechs.contains(name.trim().toLowerCase())) {
                    gaps.add(GapDetail.builder()
                            .category("PROJECT_EVIDENCE")
                            .name(name.trim())
                            .priority(GapPriority.MEDIUM)
                            .requirementType(RequirementType.PREFERRED)
                            .status(GapStatus.WEAK_EVIDENCE)
                            .reason(name.trim() + " is present in the candidate's skills but is not demonstrated in the most relevant project.")
                            .build());
                }
            }
        }

        return gaps;
    }

    private List<GapDetail> extractExperienceGaps(ExperienceScoreBreakdown experience) {
        if (experience == null || experience.isMeetsRequirement() || experience.getRequiredYears() <= 0) {
            return Collections.emptyList();
        }

        String reqStr = formatYears(experience.getRequiredYears());
        String candStr = formatYears(experience.getCandidateYears());

        return Collections.singletonList(GapDetail.builder()
                .category("EXPERIENCE")
                .name("Professional Experience")
                .priority(GapPriority.CRITICAL)
                .requirementType(RequirementType.REQUIRED)
                .status(GapStatus.REQUIREMENT_NOT_MET)
                .required(reqStr)
                .candidate(candStr)
                .reason("The role requires " + reqStr + " while the resume demonstrates " + candStr + ".")
                .build());
    }

    private List<GapDetail> extractEducationGaps(EducationScoreBreakdown education) {
        if (education == null || education.isMeetsRequirement()) {
            return Collections.emptyList();
        }

        List<GapDetail> gaps = new ArrayList<>();

        if (!education.isDegreeMatched() && education.getRequiredDegree() != null && !education.getRequiredDegree().isBlank()) {
            String req = education.getRequiredDegree().trim();
            String cand = (education.getCandidateDegree() != null && !education.getCandidateDegree().isBlank())
                    ? education.getCandidateDegree().trim()
                    : "None";

            gaps.add(GapDetail.builder()
                    .category("EDUCATION")
                    .name("Degree Level (" + req + ")")
                    .priority(GapPriority.CRITICAL)
                    .requirementType(RequirementType.REQUIRED)
                    .status(GapStatus.REQUIREMENT_NOT_MET)
                    .required(req)
                    .candidate(cand)
                    .reason("The role requires a " + req + " degree while the candidate has " + cand + ".")
                    .build());
        }

        if (!education.isFieldMatched() && education.getRequiredField() != null && !education.getRequiredField().isBlank()) {
            String req = education.getRequiredField().trim();
            String cand = (education.getCandidateField() != null && !education.getCandidateField().isBlank())
                    ? education.getCandidateField().trim()
                    : "None";

            gaps.add(GapDetail.builder()
                    .category("EDUCATION")
                    .name("Field of Study (" + req + ")")
                    .priority(GapPriority.CRITICAL)
                    .requirementType(RequirementType.REQUIRED)
                    .status(GapStatus.REQUIREMENT_NOT_MET)
                    .required(req)
                    .candidate(cand)
                    .reason("The role requires field of study in " + req + " while the candidate has " + cand + ".")
                    .build());
        }

        return gaps;
    }

    private List<GapDetail> extractCertificationGaps(CertificationScoreBreakdown certs) {
        if (certs == null) return Collections.emptyList();
        List<GapDetail> gaps = new ArrayList<>();

        if (certs.getMissingRequired() != null) {
            for (String name : certs.getMissingRequired()) {
                if (name == null || name.isBlank()) continue;
                gaps.add(GapDetail.builder()
                        .category("CERTIFICATION")
                        .name(name.trim())
                        .priority(GapPriority.CRITICAL)
                        .requirementType(RequirementType.REQUIRED)
                        .status(GapStatus.MISSING)
                        .reason(name.trim() + " is a mandatory certification for this role.")
                        .build());
            }
        }

        if (certs.getMissingPreferred() != null) {
            for (String name : certs.getMissingPreferred()) {
                if (name == null || name.isBlank()) continue;
                gaps.add(GapDetail.builder()
                        .category("CERTIFICATION")
                        .name(name.trim())
                        .priority(GapPriority.LOW)
                        .requirementType(RequirementType.PREFERRED)
                        .status(GapStatus.MISSING)
                        .reason(name.trim() + " is a preferred certification for this role.")
                        .build());
            }
        }

        return gaps;
    }

    private List<GapDetail> extractSoftSkillGaps(SoftSkillScoreBreakdown softSkills) {
        if (softSkills == null || softSkills.getMissing() == null) return Collections.emptyList();
        List<GapDetail> gaps = new ArrayList<>();

        for (String name : softSkills.getMissing()) {
            if (name == null || name.isBlank()) continue;
            gaps.add(GapDetail.builder()
                    .category("SOFT_SKILL")
                    .name(name.trim())
                    .priority(GapPriority.LOW)
                    .requirementType(RequirementType.PREFERRED)
                    .status(GapStatus.NO_RESUME_EVIDENCE)
                    .reason(name.trim() + " is requested by the role but is not clearly demonstrated in the resume.")
                    .build());
        }

        return gaps;
    }

    private String formatYears(double years) {
        if (years == (long) years) {
            long y = (long) years;
            return y == 1 ? "1 year" : y + " years";
        }
        return years + " years";
    }
}
