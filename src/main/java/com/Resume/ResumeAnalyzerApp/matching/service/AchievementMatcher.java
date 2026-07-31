package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.AchievementMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeAchievement;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobKeyword;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobTechnology;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class AchievementMatcher implements JobSectionMatcher<AchievementMatchResult> {

    private static final List<String> STANDARD_ACHIEVEMENT_KEYWORDS = Arrays.asList(
            "hackathon", "hack", "datathon", "competitive programming", "leetcode", "codeforces",
            "codechef", "hackerrank", "rating", "rank", "olympiad", "contest", "open source",
            "github", "contribute", "award", "scholarship", "winner", "prize", "medal",
            "gold", "silver", "bronze", "first place", "second place", "third place",
            "research", "publication", "paper", "journal", "conference", "patent"
    );

    @Override
    public AchievementMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return AchievementMatchResult.builder()
                    .matched(Collections.emptyList())
                    .score(0.0)
                    .build();
        }

        List<String> achievements = new ArrayList<>();
        if (resume.getAchievements() != null && !resume.getAchievements().trim().isEmpty()) {
            for (String part : resume.getAchievements().split("\\s*\\|\\s*")) {
                if (!part.trim().isEmpty()) {
                    achievements.add(part.trim());
                }
            }
        }
        if (resume.getAchievementsList() != null) {
            for (ResumeAchievement ra : resume.getAchievementsList()) {
                if (ra.getAchievement() != null && !ra.getAchievement().trim().isEmpty()) {
                    achievements.add(ra.getAchievement().trim());
                }
            }
        }
        achievements = achievements.stream().distinct().toList();

        List<String> jdKeywords = jobDescription.getKeywords() != null
                ? jobDescription.getKeywords().stream().map(JobKeyword::getName).filter(Objects::nonNull).toList()
                : Collections.emptyList();

        List<String> jdTechs = jobDescription.getTechnologies() != null
                ? jobDescription.getTechnologies().stream().map(JobTechnology::getName).filter(Objects::nonNull).toList()
                : Collections.emptyList();

        List<String> matched = new ArrayList<>();

        for (String achievement : achievements) {
            if (achievement == null || achievement.trim().isEmpty()) continue;
            boolean isMatched = false;

            // Check standard achievement terms
            for (String term : STANDARD_ACHIEVEMENT_KEYWORDS) {
                if (containsTerm(achievement, term)) {
                    isMatched = true;
                    break;
                }
            }

            // Check JD keywords
            if (!isMatched) {
                for (String keyword : jdKeywords) {
                    if (containsTerm(achievement, keyword)) {
                        isMatched = true;
                        break;
                    }
                }
            }

            // Check JD technologies
            if (!isMatched) {
                for (String tech : jdTechs) {
                    if (containsTerm(achievement, tech)) {
                        isMatched = true;
                        break;
                    }
                }
            }

            if (isMatched) {
                matched.add(achievement.trim());
            }
        }

        List<String> uniqueMatched = matched.stream().distinct().toList();
        double score = achievements.isEmpty() ? 0.0 : ((double) uniqueMatched.size() / achievements.size()) * 100.0;

        return AchievementMatchResult.builder()
                .matched(uniqueMatched)
                .score(score)
                .build();
    }

    private boolean containsTerm(String text, String term) {
        if (text == null || term == null || term.trim().isEmpty()) {
            return false;
        }
        String normalizedText = text.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        String normalizedTerm = term.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        try {
            Pattern pattern = Pattern.compile("\\b" + Pattern.quote(normalizedTerm) + "\\b");
            return pattern.matcher(normalizedText).find();
        } catch (Exception e) {
            return normalizedText.contains(normalizedTerm);
        }
    }
}
