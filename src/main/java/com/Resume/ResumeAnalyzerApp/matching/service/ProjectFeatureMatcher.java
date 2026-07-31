package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobResponsibility;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProjectFeature;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProjectFeatureMatcher {

    public static class MatchResult {
        public List<String> matchedFeatures = new ArrayList<>();
        public Double score = null;
        public boolean applicable = false;
    }

    public MatchResult match(ResumeProject project, JobDescription jd) {
        MatchResult result = new MatchResult();

        List<JobResponsibility> responsibilities = (jd != null && jd.getResponsibilities() != null)
                ? jd.getResponsibilities()
                : Collections.emptyList();

        if (responsibilities.isEmpty()) {
            result.applicable = false;
            result.score = null;
            return result;
        }

        List<String> respTexts = responsibilities.stream()
                .map(JobResponsibility::getName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        if (respTexts.isEmpty()) {
            result.applicable = false;
            result.score = null;
            return result;
        }

        result.applicable = true;

        List<String> projectFeatures = new ArrayList<>();
        if (project != null && project.getFeatures() != null) {
            for (ResumeProjectFeature f : project.getFeatures()) {
                if (f.getFeature() != null && !f.getFeature().trim().isEmpty()) {
                    projectFeatures.add(f.getFeature().trim());
                }
            }
        }

        if (projectFeatures.isEmpty()) {
            result.score = 0.0;
            return result;
        }

        Set<String> matchedSet = new LinkedHashSet<>();
        int matchedCount = 0;

        for (String feat : projectFeatures) {
            String cleanFeat = cleanString(feat);
            if (cleanFeat.isBlank()) continue;

            boolean isMatched = false;
            for (String resp : respTexts) {
                String cleanResp = cleanString(resp);
                if (cleanResp.contains(cleanFeat) || cleanFeat.contains(cleanResp)) {
                    isMatched = true;
                    break;
                }
                // Token overlap check for features (e.g. "REST API" vs "building RESTful APIs")
                if (isTokenOverlap(cleanFeat, cleanResp)) {
                    isMatched = true;
                    break;
                }
            }

            if (isMatched) {
                matchedSet.add(feat);
                matchedCount++;
            }
        }

        result.matchedFeatures = new ArrayList<>(matchedSet);

        // Score based on proportion of candidate features that match JD responsibilities, capped at 100%
        result.score = ((double) matchedCount / projectFeatures.size()) * 100.0;
        result.score = Math.min(100.0, Math.max(0.0, result.score));
        return result;
    }

    private boolean isTokenOverlap(String s1, String s2) {
        String[] tokens1 = s1.split("\\s+");
        String[] tokens2 = s2.split("\\s+");
        for (String t1 : tokens1) {
            if (t1.length() >= 4) {
                for (String t2 : tokens2) {
                    if (t2.length() >= 4 && (t1.equals(t2) || t1.contains(t2) || t2.contains(t1))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private String cleanString(String s) {
        if (s == null) return "";
        return s.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").trim();
    }
}
