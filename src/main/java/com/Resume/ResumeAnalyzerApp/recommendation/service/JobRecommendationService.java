package com.Resume.ResumeAnalyzerApp.recommendation.service;

import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.job.entity.JobStatus;
import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import com.Resume.ResumeAnalyzerApp.job.repository.JobRepository;
import com.Resume.ResumeAnalyzerApp.matching.dto.ATSScoreResult;
import com.Resume.ResumeAnalyzerApp.recommendation.dto.JobRecommendationResponse;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import com.Resume.ResumeAnalyzerApp.scoring.ATSScoringService;
import com.Resume.ResumeAnalyzerApp.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobRecommendationService {

    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final ATSScoringService atsScoringService;

    @Value("${recommendation.candidate-limit:100}")
    private int candidateLimit = 100;

    @Transactional(readOnly = true)
    public List<JobRecommendationResponse> getRecommendations(
            Long resumeId,
            String location,
            JobType jobType,
            Integer minExperience,
            Integer maxExperience,
            String degree,
            Integer limit,
            User currentUser) {

        int resultLimit = (limit != null && limit > 0) ? limit : 5;

        // 1. Load Resume & Security Ownership Check
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found with ID: " + resumeId));

        if (currentUser != null && resume.getUser() != null && !resume.getUser().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Unauthorized access to resume ID: " + resumeId);
        }

        // Extract normalized resume skill names
        List<String> resumeSkills = resume.getSkills().stream()
                .map(ResumeSkill::getName)
                .filter(name -> name != null && !name.isBlank())
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        // 2. Candidate Retrieval at DB Level
        List<Job> candidateJobs;
        PageRequest pageRequest = PageRequest.of(0, candidateLimit);

        if (!resumeSkills.isEmpty()) {
            candidateJobs = jobRepository.findCandidateJobsWithSkills(
                    JobStatus.ACTIVE,
                    (location != null && !location.isBlank()) ? location.trim() : null,
                    jobType,
                    resumeSkills,
                    pageRequest
            );
        } else {
            candidateJobs = jobRepository.findCandidateJobsWithoutSkills(
                    JobStatus.ACTIVE,
                    (location != null && !location.isBlank()) ? location.trim() : null,
                    jobType,
                    pageRequest
            );
        }

        // 3. Mandatory Eligibility Filtering
        double candidateTotalExpYears = calculateTotalExperienceYears(resume);

        List<Job> eligibleJobs = candidateJobs.stream()
                .filter(job -> isEligible(job, resume, candidateTotalExpYears, minExperience, maxExperience, degree))
                .collect(Collectors.toList());

        // 4. Full ATS Matching & Scoring
        List<JobRecommendationResponse> recommendations = new ArrayList<>();

        for (Job job : eligibleJobs) {
            JobDescription jd = job.getJobDescription();
            if (jd == null) {
                continue;
            }

            ATSScoreResult atsResult = atsScoringService.score(resume.getId(), jd.getId());

            recommendations.add(JobRecommendationResponse.builder()
                    .jobId(job.getId())
                    .title(job.getTitle())
                    .company(job.getCompany())
                    .location(job.getLocation())
                    .jobType(job.getJobType())
                    .match(atsResult)
                    .build());
        }

        // 5. Ranking (Score DESC) & Top N
        return recommendations.stream()
                .sorted(Comparator.comparingInt((JobRecommendationResponse r) -> r.getMatch() != null ? r.getMatch().getAtsScore() : 0).reversed())
                .limit(resultLimit)
                .collect(Collectors.toList());
    }

    private boolean isEligible(Job job, Resume resume, double candidateExpYears, Integer minExpFilter, Integer maxExpFilter, String degreeFilter) {
        JobDescription jd = job.getJobDescription();
        if (jd == null) {
            return true;
        }

        // Mandatory experience check from JD
        double minRequiredExp = parseMinExperience(jd.getRequiredExperience());
        if (minRequiredExp > 0 && candidateExpYears < minRequiredExp) {
            return false;
        }

        // Optional user experience range filter
        if (minExpFilter != null && candidateExpYears < minExpFilter) {
            return false;
        }
        if (maxExpFilter != null && candidateExpYears > maxExpFilter) {
            return false;
        }

        // Degree filter / JD mandatory degree check
        if (degreeFilter != null && !degreeFilter.isBlank()) {
            boolean degreeMatches = resume.getEducation().stream()
                    .anyMatch(edu -> edu.getDegree() != null && edu.getDegree().equalsIgnoreCase(degreeFilter.trim()));
            if (!degreeMatches) {
                return false;
            }
        }

        return true;
    }

    private double calculateTotalExperienceYears(Resume resume) {
        if (resume.getExperiences() == null || resume.getExperiences().isEmpty()) {
            return 0.0;
        }
        double totalYears = 0.0;
        for (ResumeExperience exp : resume.getExperiences()) {
            if (exp.getYearsOfExperience() != null && exp.getYearsOfExperience() > 0) {
                totalYears += exp.getYearsOfExperience();
            } else {
                java.time.YearMonth start = parseYearMonth(exp.getStartDate(), null);
                java.time.YearMonth end = parseYearMonth(exp.getEndDate(), java.time.YearMonth.now());
                if (start != null) {
                    long months = java.time.temporal.ChronoUnit.MONTHS.between(start, end);
                    if (months > 0) {
                        totalYears += (months / 12.0);
                    }
                }
            }
        }
        return totalYears;
    }

    private java.time.YearMonth parseYearMonth(String dateStr, java.time.YearMonth fallback) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return fallback;
        }
        String s = dateStr.trim().toLowerCase();
        if (s.contains("present") || s.contains("current") || s.contains("now") || s.contains("ongoing") || s.contains("active")) {
            return java.time.YearMonth.now();
        }
        Pattern yearPat = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");
        Matcher yearMat = yearPat.matcher(s);
        int year = 0;
        if (yearMat.find()) {
            year = Integer.parseInt(yearMat.group(1));
        } else {
            return fallback;
        }
        int month = 1;
        String[] monthNames = {"jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
        for (int i = 0; i < monthNames.length; i++) {
            if (s.contains(monthNames[i])) {
                month = i + 1;
                break;
            }
        }
        try {
            return java.time.YearMonth.of(year, month);
        } catch (Exception e) {
            return fallback;
        }
    }

    private double parseMinExperience(String expStr) {
        if (expStr == null || expStr.isBlank()) {
            return 0.0;
        }
        Pattern pattern = Pattern.compile("(\\d+(\\.\\d+)?)");
        Matcher matcher = pattern.matcher(expStr);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException ignored) {
            }
        }
        return 0.0;
    }
}
