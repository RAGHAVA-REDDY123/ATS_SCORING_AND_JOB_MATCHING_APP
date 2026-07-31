package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.CertificationMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeCertification;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobCertification;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CertificationMatcher implements JobSectionMatcher<CertificationMatchResult> {

    @Override
    public CertificationMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return CertificationMatchResult.builder()
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .score(0.0)
                    .build();
        }

        List<String> jdCertifications = jobDescription.getCertifications() != null
                ? jobDescription.getCertifications().stream().map(JobCertification::getName).filter(Objects::nonNull).map(String::trim).toList()
                : Collections.emptyList();

        List<ResumeCertification> resumeCerts = resume.getCertifications() != null
                ? resume.getCertifications()
                : Collections.emptyList();

        Set<String> resumeCertsSet = new HashSet<>();
        resumeCerts.stream()
                .map(ResumeCertification::getName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .forEach(c -> resumeCertsSet.add(c.toLowerCase()));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String cert : jdCertifications) {
            if (resumeCertsSet.contains(cert.toLowerCase())) {
                matched.add(cert);
            } else {
                missing.add(cert);
            }
        }

        List<String> uniqueMatched = matched.stream().distinct().toList();
        List<String> uniqueMissing = missing.stream().distinct().toList();

        int totalRequired = uniqueMatched.size() + uniqueMissing.size();
        double score = totalRequired == 0 ? 100.0 : ((double) uniqueMatched.size() / totalRequired) * 100.0;

        return CertificationMatchResult.builder()
                .matched(uniqueMatched)
                .missing(uniqueMissing)
                .missingRequired(Collections.emptyList())
                .missingPreferred(uniqueMissing)
                .score(score)
                .build();
    }
}
