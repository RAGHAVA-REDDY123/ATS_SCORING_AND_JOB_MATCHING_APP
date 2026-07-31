package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.JobMatchingResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.repository.JobDescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobMatchingServiceImpl implements JobMatchingService {

    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final SkillMatcher skillMatcher;
    private final SoftSkillMatcher softSkillMatcher;
    private final ExperienceMatcher experienceMatcher;
    private final ProjectMatcher projectMatcher;
    private final EducationMatcher educationMatcher;
    private final CertificationMatcher certificationMatcher;
    private final KeywordMatcher keywordMatcher;
    private final AchievementMatcher achievementMatcher;

    @Override
    @Transactional(readOnly = true)
    public JobMatchingResult match(Long resumeId, Long jobDescriptionId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found with ID: " + resumeId));

        JobDescription jobDescription = jobDescriptionRepository.findById(jobDescriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Job Description not found with ID: " + jobDescriptionId));

        return JobMatchingResult.builder()
                .skills(skillMatcher.match(resume, jobDescription))
                .softSkills(softSkillMatcher.match(resume, jobDescription))
                .experience(experienceMatcher.match(resume, jobDescription))
                .projects(projectMatcher.match(resume, jobDescription))
                .education(educationMatcher.match(resume, jobDescription))
                .certifications(certificationMatcher.match(resume, jobDescription))
                .keywords(keywordMatcher.match(resume, jobDescription))
                .achievements(achievementMatcher.match(resume, jobDescription))
                .build();
    }
}
