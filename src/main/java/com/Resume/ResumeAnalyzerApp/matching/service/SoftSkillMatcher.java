package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.SoftSkillMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobSoftSkill;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SoftSkillMatcher implements JobSectionMatcher<SoftSkillMatchResult> {

    @Override
    public SoftSkillMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return SoftSkillMatchResult.builder()
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .score(0.0)
                    .build();
        }

        List<String> jdSoftSkills = jobDescription.getSoftSkills() != null
                ? jobDescription.getSoftSkills().stream().map(JobSoftSkill::getName).filter(Objects::nonNull).map(String::trim).toList()
                : Collections.emptyList();

        List<String> resumeSkills = resume.getSkills() != null
                ? resume.getSkills().stream().map(ResumeSkill::getName).filter(Objects::nonNull).map(String::trim).toList()
                : Collections.emptyList();

        Set<String> resumeSkillsSet = new HashSet<>();
        resumeSkills.forEach(s -> resumeSkillsSet.add(s.toLowerCase()));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String softSkill : jdSoftSkills) {
            if (resumeSkillsSet.contains(softSkill.toLowerCase())) {
                matched.add(softSkill);
            } else {
                missing.add(softSkill);
            }
        }

        List<String> uniqueMatched = matched.stream().distinct().toList();
        List<String> uniqueMissing = missing.stream().distinct().toList();

        int totalRequired = uniqueMatched.size() + uniqueMissing.size();
        double score = totalRequired == 0 ? 100.0 : ((double) uniqueMatched.size() / totalRequired) * 100.0;

        return SoftSkillMatchResult.builder()
                .matched(uniqueMatched)
                .missing(uniqueMissing)
                .score(score)
                .build();
    }
}
