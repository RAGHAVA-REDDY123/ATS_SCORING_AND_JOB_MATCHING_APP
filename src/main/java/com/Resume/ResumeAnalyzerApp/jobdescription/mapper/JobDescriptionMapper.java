package com.Resume.ResumeAnalyzerApp.jobdescription.mapper;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.*;
import com.Resume.ResumeAnalyzerApp.jobdescription.model.ParsedJobDescription;
import com.Resume.ResumeAnalyzerApp.normalization.service.CertificationNormalizer;
import com.Resume.ResumeAnalyzerApp.normalization.service.DegreeNormalizer;
import com.Resume.ResumeAnalyzerApp.normalization.service.SkillNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobDescriptionMapper {

    private final SkillNormalizer skillNormalizer;
    private final DegreeNormalizer degreeNormalizer;
    private final CertificationNormalizer certificationNormalizer;

    public JobDescription toEntity(ParsedJobDescription parsed) {
        if (parsed == null) {
            return null;
        }

        JobDescription jd = JobDescription.builder()
                .jobTitle(parsed.getJobTitle() != null ? parsed.getJobTitle().trim() : "")
                .company(parsed.getCompany() != null ? parsed.getCompany().trim() : "")
                .requiredExperience(parsed.getRequiredExperience() != null ? parsed.getRequiredExperience().trim() : "")
                .requiredDegree(degreeNormalizer.normalize(parsed.getRequiredDegree()))
                .requiredField(parsed.getRequiredField() != null ? parsed.getRequiredField().trim() : "")
                .preferredInstituteGroups(parsed.getPreferredInstituteGroups() != null ? parsed.getPreferredInstituteGroups() : new java.util.ArrayList<>())
                .build();

        if (parsed.getRequiredSkills() != null) {
            for (String skill : parsed.getRequiredSkills()) {
                if (skill != null && !skill.trim().isEmpty()) {
                    String norm = skillNormalizer.normalize(skill.trim());
                    jd.addRequiredSkill(JobRequiredSkill.builder().name(norm).build());
                }
            }
        }

        if (parsed.getPreferredSkills() != null) {
            for (String skill : parsed.getPreferredSkills()) {
                if (skill != null && !skill.trim().isEmpty()) {
                    String norm = skillNormalizer.normalize(skill.trim());
                    jd.addPreferredSkill(JobPreferredSkill.builder().name(norm).build());
                }
            }
        }

        if (parsed.getSoftSkills() != null) {
            for (String skill : parsed.getSoftSkills()) {
                if (skill != null && !skill.trim().isEmpty()) {
                    String norm = skillNormalizer.normalize(skill.trim());
                    jd.addSoftSkill(JobSoftSkill.builder().name(norm).build());
                }
            }
        }

        if (parsed.getKeywords() != null) {
            for (String keyword : parsed.getKeywords()) {
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String norm = skillNormalizer.normalize(keyword.trim());
                    jd.addKeyword(JobKeyword.builder().name(norm).build());
                }
            }
        }

        if (parsed.getTechnologies() != null) {
            for (String tech : parsed.getTechnologies()) {
                if (tech != null && !tech.trim().isEmpty()) {
                    String norm = skillNormalizer.normalize(tech.trim());
                    jd.addTechnology(JobTechnology.builder().name(norm).build());
                }
            }
        }

        if (parsed.getCertifications() != null) {
            for (String cert : parsed.getCertifications()) {
                if (cert != null && !cert.trim().isEmpty()) {
                    String norm = certificationNormalizer.normalize(cert.trim());
                    jd.addCertification(JobCertification.builder().name(norm).build());
                }
            }
        }

        if (parsed.getResponsibilities() != null) {
            for (String resp : parsed.getResponsibilities()) {
                if (resp != null && !resp.trim().isEmpty()) {
                    jd.addResponsibility(JobResponsibility.builder().name(resp.trim()).build());
                }
            }
        }

        return jd;
    }
}
