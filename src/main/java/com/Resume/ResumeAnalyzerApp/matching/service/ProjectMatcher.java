package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.matching.dto.IndividualProjectMatch;
import com.Resume.ResumeAnalyzerApp.matching.dto.ProjectMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProjectMatcher implements JobSectionMatcher<ProjectMatchResult> {

    private final ProjectTechnologyMatcher technologyMatcher;
    private final ProjectFeatureMatcher featureMatcher;
    private final ProjectKeywordMatcher keywordMatcher;

    @Value("${matching.project.strategy:BEST_PROJECT}")
    private String matchingStrategy;

    public static final double BASE_TECH_WEIGHT = 0.50;
    public static final double BASE_FEAT_WEIGHT = 0.35;
    public static final double BASE_KW_WEIGHT = 0.15;

    @Override
    public ProjectMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return ProjectMatchResult.builder()
                    .overallScore(0.0)
                    .strategy("BEST_PROJECT")
                    .bestProject("None")
                    .projects(Collections.emptyList())
                    .build();
        }

        List<ResumeProject> resumeProjects = resume.getProjects() != null
                ? resume.getProjects()
                : Collections.emptyList();

        List<IndividualProjectMatch> evaluatedProjects = new ArrayList<>();

        for (ResumeProject proj : resumeProjects) {
            // 1. Evaluate individual matchers
            ProjectTechnologyMatcher.MatchResult techResult = technologyMatcher.match(proj, jobDescription);
            ProjectFeatureMatcher.MatchResult featResult = featureMatcher.match(proj, jobDescription);
            ProjectKeywordMatcher.MatchResult kwResult = keywordMatcher.match(proj, jobDescription);

            // 2. Dynamic Weight Normalization
            double applicableWeightSum = 0.0;
            if (techResult.applicable) applicableWeightSum += BASE_TECH_WEIGHT;
            if (featResult.applicable) applicableWeightSum += BASE_FEAT_WEIGHT;
            if (kwResult.applicable) applicableWeightSum += BASE_KW_WEIGHT;

            double overallProjectScore = 0.0;
            if (applicableWeightSum > 0.0) {
                double weightedSum = 0.0;
                if (techResult.applicable && techResult.score != null) {
                    weightedSum += techResult.score * BASE_TECH_WEIGHT;
                }
                if (featResult.applicable && featResult.score != null) {
                    weightedSum += featResult.score * BASE_FEAT_WEIGHT;
                }
                if (kwResult.applicable && kwResult.score != null) {
                    weightedSum += kwResult.score * BASE_KW_WEIGHT;
                }
                overallProjectScore = weightedSum / applicableWeightSum;
            }

            overallProjectScore = Math.round(overallProjectScore * 10.0) / 10.0;

            String reason = generateReason(proj.getName(), techResult, featResult, kwResult, overallProjectScore);

            evaluatedProjects.add(IndividualProjectMatch.builder()
                    .name(proj.getName() != null ? proj.getName().trim() : "Unnamed Project")
                    .technologyScore(techResult.applicable && techResult.score != null ? Math.round(techResult.score * 10.0) / 10.0 : null)
                    .featureScore(featResult.applicable && featResult.score != null ? Math.round(featResult.score * 10.0) / 10.0 : null)
                    .keywordScore(kwResult.applicable && kwResult.score != null ? Math.round(kwResult.score * 10.0) / 10.0 : null)
                    .overallScore(overallProjectScore)
                    .matchedTechnologies(techResult.matchedTechnologies)
                    .matchedFeatures(featResult.matchedFeatures)
                    .matchedKeywords(kwResult.matchedKeywords)
                    .reason(reason)
                    .build());
        }

        if (evaluatedProjects.isEmpty()) {
            return ProjectMatchResult.builder()
                    .overallScore(0.0)
                    .strategy(matchingStrategy)
                    .bestProject("None")
                    .projects(Collections.emptyList())
                    .build();
        }

        // Sort projects descending by score
        evaluatedProjects.sort((p1, p2) -> Double.compare(p2.getOverallScore(), p1.getOverallScore()));

        String bestProjectName = evaluatedProjects.get(0).getName();
        double aggregatedScore = evaluatedProjects.get(0).getOverallScore();
        aggregatedScore = Math.round(aggregatedScore * 10.0) / 10.0;

        return ProjectMatchResult.builder()
                .overallScore(aggregatedScore)
                .strategy(matchingStrategy)
                .bestProject(bestProjectName)
                .projects(evaluatedProjects)
                .build();
    }

    private String generateReason(String projName,
                                  ProjectTechnologyMatcher.MatchResult tech,
                                  ProjectFeatureMatcher.MatchResult feat,
                                  ProjectKeywordMatcher.MatchResult kw,
                                  double overall) {
        StringBuilder sb = new StringBuilder();
        sb.append("This project ");
        if (overall >= 75) {
            sb.append("demonstrates strong relevance to the role with matching technologies and functionality.");
        } else if (overall >= 40) {
            sb.append("shows moderate relevance with partial technology or feature overlap.");
        } else {
            sb.append("has limited technology and feature alignment with the target role.");
        }
        return sb.toString();
    }
}
