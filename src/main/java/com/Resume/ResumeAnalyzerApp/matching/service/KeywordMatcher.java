package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.KeywordMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.*;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobKeyword;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class KeywordMatcher implements JobSectionMatcher<KeywordMatchResult> {

    @Override
    public KeywordMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return KeywordMatchResult.builder()
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .score(0.0)
                    .build();
        }

        List<String> jdKeywords = jobDescription.getKeywords() != null
                ? jobDescription.getKeywords().stream().map(JobKeyword::getName).filter(Objects::nonNull).toList()
                : Collections.emptyList();

        // Gather all resume content into a single string
        StringBuilder resumeText = new StringBuilder();

        if (resume.getSummary() != null) {
            resumeText.append(resume.getSummary()).append(" ");
        }

        if (resume.getSkills() != null) {
            for (ResumeSkill skill : resume.getSkills()) {
                if (skill.getName() != null) {
                    resumeText.append(skill.getName()).append(" ");
                }
            }
        }

        if (resume.getProjects() != null) {
            for (ResumeProject project : resume.getProjects()) {
                if (project.getName() != null) resumeText.append(project.getName()).append(" ");
                if (project.getDescription() != null) resumeText.append(project.getDescription()).append(" ");
                if (project.getTechnologies() != null) {
                    resumeText.append(String.join(" ", project.getTechnologies())).append(" ");
                }
            }
        }

        if (resume.getExperiences() != null) {
            for (ResumeExperience experience : resume.getExperiences()) {
                if (experience.getRole() != null) resumeText.append(experience.getRole()).append(" ");
                if (experience.getCompany() != null) resumeText.append(experience.getCompany()).append(" ");
                if (experience.getDescription() != null) resumeText.append(experience.getDescription()).append(" ");
            }
        }

        if (resume.getAchievements() != null) {
            resumeText.append(resume.getAchievements().replace(" | ", " ")).append(" ");
        }

        if (resume.getAchievementsList() != null) {
            for (ResumeAchievement achievement : resume.getAchievementsList()) {
                if (achievement.getAchievement() != null) {
                    resumeText.append(achievement.getAchievement()).append(" ");
                }
            }
        }

        String combinedResumeText = resumeText.toString();

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String keyword : jdKeywords) {
            if (keyword == null || keyword.trim().isEmpty()) continue;
            if (containsKeyword(combinedResumeText, keyword)) {
                matched.add(keyword.trim());
            } else {
                missing.add(keyword.trim());
            }
        }

        List<String> uniqueMatched = matched.stream().distinct().toList();
        List<String> uniqueMissing = missing.stream().distinct().toList();

        int totalKeywords = uniqueMatched.size() + uniqueMissing.size();
        double score = totalKeywords == 0 ? 100.0 : ((double) uniqueMatched.size() / totalKeywords) * 100.0;

        return KeywordMatchResult.builder()
                .matched(uniqueMatched)
                .missing(uniqueMissing)
                .score(score)
                .build();
    }

    private boolean containsKeyword(String text, String keyword) {
        if (text == null || keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        String normalizedText = text.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        String normalizedKeyword = keyword.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        try {
            Pattern pattern = Pattern.compile("\\b" + Pattern.quote(normalizedKeyword) + "\\b");
            return pattern.matcher(normalizedText).find();
        } catch (Exception e) {
            return normalizedText.contains(normalizedKeyword);
        }
    }
}
