package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.ExperienceMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ExperienceMatcher implements JobSectionMatcher<ExperienceMatchResult> {

    @Override
    public ExperienceMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return ExperienceMatchResult.builder()
                    .candidateYears(0)
                    .requiredYears(0)
                    .meetsRequirement(false)
                    .score(0.0)
                    .build();
        }

        // Calculate candidate experience years
        int totalMonths = 0;
        List<ResumeExperience> experiences = resume.getExperiences() != null
                ? resume.getExperiences()
                : Collections.emptyList();

        for (ResumeExperience exp : experiences) {
            if (exp.getYearsOfExperience() != null && exp.getYearsOfExperience() > 0) {
                totalMonths += (int) Math.round(exp.getYearsOfExperience() * 12.0);
            } else {
                YearMonth start = parseYearMonth(exp.getStartDate(), null);
                YearMonth end = parseYearMonth(exp.getEndDate(), YearMonth.now());
                if (start != null) {
                    long months = ChronoUnit.MONTHS.between(start, end);
                    if (months >= 0) {
                        totalMonths += (int) months;
                    }
                }
            }
        }
        int candidateYears = Math.max(0, (int) Math.round(totalMonths / 12.0));

        // Parse required experience years from JD
        int requiredYears = parseRequiredYears(jobDescription.getRequiredExperience());

        boolean meetsRequirement = candidateYears >= requiredYears;

        // Calculate score based strictly on years of experience
        double score = (requiredYears == 0) ? 100.0 : Math.min(100.0, (candidateYears * 100.0 / requiredYears));

        return ExperienceMatchResult.builder()
                .candidateYears(candidateYears)
                .requiredYears(requiredYears)
                .meetsRequirement(meetsRequirement)
                .score(score)
                .build();
    }

    private YearMonth parseYearMonth(String dateStr, YearMonth fallback) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return fallback;
        }
        String s = dateStr.trim().toLowerCase();
        if (s.contains("Present") || s.contains("current") || s.contains("now") || s.contains("ongoing") || s.contains("active")) {
            return YearMonth.now();
        }

        // Search for a 4-digit year (19xx or 20xx)
        Pattern yearPat = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");
        Matcher yearMat = yearPat.matcher(s);
        int year = 0;
        if (yearMat.find()) {
            year = Integer.parseInt(yearMat.group(1));
        } else {
            return fallback;
        }

        // Search for month names
        int month = 1;
        String[] monthNames = {"jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
        boolean foundMonthName = false;
        for (int i = 0; i < monthNames.length; i++) {
            if (s.contains(monthNames[i])) {
                month = i + 1;
                foundMonthName = true;
                break;
            }
        }

        if (!foundMonthName) {
            // Find any 1 or 2 digit number between 1 and 12 that is not the year
            String withoutYear = s.replace(String.valueOf(year), "").trim();
            Pattern monthNumPat = Pattern.compile("\\b(0?[1-9]|1[0-2])\\b");
            Matcher monthMat = monthNumPat.matcher(withoutYear);
            if (monthMat.find()) {
                month = Integer.parseInt(monthMat.group(1));
            }
        }

        try {
            return YearMonth.of(year, month);
        } catch (Exception e) {
            return fallback;
        }
    }

    private int parseRequiredYears(String requiredExpStr) {
        if (requiredExpStr == null || requiredExpStr.trim().isEmpty()) {
            return 0;
        }
        Pattern pat = Pattern.compile("\\b(\\d+)\\b");
        Matcher mat = pat.matcher(requiredExpStr);
        if (mat.find()) {
            return Integer.parseInt(mat.group(1));
        }
        return 0;
    }
}
