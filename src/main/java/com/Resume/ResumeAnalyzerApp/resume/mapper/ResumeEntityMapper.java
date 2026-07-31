package com.Resume.ResumeAnalyzerApp.resume.mapper;

import com.Resume.ResumeAnalyzerApp.aggregator.service.SkillAggregatorService;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedCertification;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedEducation;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedExperience;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedLink;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedProject;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.resume.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.Resume.ResumeAnalyzerApp.normalization.service.CertificationNormalizer;
import com.Resume.ResumeAnalyzerApp.normalization.service.DegreeNormalizer;
import com.Resume.ResumeAnalyzerApp.normalization.service.EducationNormalizer;
import com.Resume.ResumeAnalyzerApp.normalization.service.SkillNormalizer;

@Component
@RequiredArgsConstructor
public class ResumeEntityMapper {

    private final SkillAggregatorService skillAggregatorService;
    private final SkillNormalizer skillNormalizer;
    private final EducationNormalizer educationNormalizer;
    private final DegreeNormalizer degreeNormalizer;
    private final CertificationNormalizer certificationNormalizer;

    public Resume toEntity(ParsedResume parsedResume) {
        Resume resume = Resume.builder()
                .name(parsedResume.getName())
                .email(parsedResume.getEmail())
                .phone(parsedResume.getPhone())
                .summary(parsedResume.getSummary())
                .achievements(parsedResume.getAchievements() != null ? String.join(" | ", parsedResume.getAchievements()) : null)
                .extracurriculars(parsedResume.getExtracurriculars() != null ? String.join(" | ", parsedResume.getExtracurriculars()) : null)
                .build();

        applyParsedData(resume, parsedResume);

        return resume;
    }

    public void updateResume(Resume resume, ParsedResume parsedResume) {
        resume.setName(parsedResume.getName());
        resume.setEmail(parsedResume.getEmail());
        resume.setPhone(parsedResume.getPhone());
        resume.setSummary(parsedResume.getSummary());
        resume.setAchievements(parsedResume.getAchievements() != null ? String.join(" | ", parsedResume.getAchievements()) : null);
        resume.setExtracurriculars(parsedResume.getExtracurriculars() != null ? String.join(" | ", parsedResume.getExtracurriculars()) : null);

        resume.clearParsedData();
        applyParsedData(resume, parsedResume);
    }

    private void applyParsedData(Resume resume, ParsedResume parsedResume) {
        // Aggregate skills from all sections, normalize, and store
        Set<String> aggregatedSkills = skillAggregatorService.aggregateSkills(parsedResume);
        for (String skillName : aggregatedSkills) {
            resume.addSkill(ResumeSkill.builder().name(skillName).build());
        }

        if (parsedResume.getProjects() != null) {
            for (ParsedProject parsedProject : parsedResume.getProjects()) {
                resume.addProject(toProjectEntity(parsedProject));
            }
        }

        if (parsedResume.getExperiences() != null) {
            for (ParsedExperience parsedExperience : parsedResume.getExperiences()) {
                resume.addExperience(toExperienceEntity(parsedExperience));
            }
        }

        if (parsedResume.getEducation() != null) {
            for (ParsedEducation parsedEducation : parsedResume.getEducation()) {
                resume.addEducation(toEducationEntity(parsedEducation));
            }
        }

        if (parsedResume.getCertifications() != null) {
            for (ParsedCertification parsedCertification : parsedResume.getCertifications()) {
                resume.addCertification(toCertificationEntity(parsedCertification));
            }
        }

        if (parsedResume.getLinks() != null) {
            for (ParsedLink parsedLink : parsedResume.getLinks()) {
                resume.addLink(toLinkEntity(parsedLink));
            }
        }

        if (parsedResume.getAchievements() != null) {
            for (String achievementStr : parsedResume.getAchievements()) {
                if (achievementStr != null && !achievementStr.trim().isEmpty()) {
                    resume.addAchievement(ResumeAchievement.builder()
                            .achievement(achievementStr.trim())
                            .build());
                }
            }
        }
    }

    public ResumeProject toProjectEntity(ParsedProject parsedProject) {
        List<String> normalizedTechs = new ArrayList<>();
        if (parsedProject.getTechnologies() != null) {
            for (String tech : parsedProject.getTechnologies()) {
                if (tech != null && !tech.trim().isEmpty()) {
                    normalizedTechs.add(skillNormalizer.normalize(tech.trim()));
                }
            }
        }

        List<String> keywords = new ArrayList<>();
        if (parsedProject.getKeywords() != null) {
            for (String kw : parsedProject.getKeywords()) {
                if (kw != null && !kw.trim().isEmpty()) {
                    keywords.add(kw.trim());
                }
            }
        }

        ResumeProject project = ResumeProject.builder()
                .name(parsedProject.getName() != null ? parsedProject.getName().trim() : "")
                .description(parsedProject.getDescription())
                .technologies(normalizedTechs)
                .keywords(keywords)
                .build();

        if (parsedProject.getFeatures() != null) {
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            for (String f : parsedProject.getFeatures()) {
                if (f != null && !f.trim().isEmpty()) {
                    String clean = f.trim();
                    if (seen.add(clean.toLowerCase())) {
                        project.addFeature(ResumeProjectFeature.builder().feature(clean).build());
                    }
                }
            }
        }

        return project;
    }

    public ResumeExperience toExperienceEntity(ParsedExperience parsedExperience) {
        List<String> normalizedTechs = new ArrayList<>();
        if (parsedExperience.getTechnologies() != null) {
            for (String tech : parsedExperience.getTechnologies()) {
                if (tech != null && !tech.trim().isEmpty()) {
                    normalizedTechs.add(skillNormalizer.normalize(tech.trim()));
                }
            }
        }

        Double calculated = calculateYearsOfExperience(parsedExperience.getStartDate(), parsedExperience.getEndDate());
        Double yoe = (calculated > 0.0) ? calculated : (parsedExperience.getYearsOfExperience() != null ? parsedExperience.getYearsOfExperience() : 0.0);

        return ResumeExperience.builder()
                .role(parsedExperience.getRole())
                .company(parsedExperience.getCompany())
                .location(parsedExperience.getLocation())
                .startDate(parsedExperience.getStartDate())
                .endDate(parsedExperience.getEndDate())
                .yearsOfExperience(yoe)
                .description(parsedExperience.getDescription())
                .technologies(normalizedTechs)
                .build();
    }

    private Double calculateYearsOfExperience(String startDateStr, String endDateStr) {
        java.time.YearMonth start = parseYearMonth(startDateStr, null);
        java.time.YearMonth end = parseYearMonth(endDateStr, java.time.YearMonth.now());
        if (start != null && end != null) {
            long months = java.time.temporal.ChronoUnit.MONTHS.between(start, end);
            if (months >= 0) {
                return Math.round((months / 12.0) * 10.0) / 10.0;
            }
        }
        return 0.0;
    }

    private java.time.YearMonth parseYearMonth(String dateStr, java.time.YearMonth fallback) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return fallback;
        }
        String s = dateStr.trim().toLowerCase();
        if (s.contains("present") || s.contains("current") || s.contains("now") || s.contains("ongoing") || s.contains("active")) {
            return java.time.YearMonth.now();
        }

        java.util.regex.Pattern yearPat = java.util.regex.Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");
        java.util.regex.Matcher yearMat = yearPat.matcher(s);
        if (yearMat.find()) {
            int year = Integer.parseInt(yearMat.group(1));
            int month = 1;
            String[] months = {"jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
            for (int m = 0; m < months.length; m++) {
                if (s.contains(months[m])) {
                    month = m + 1;
                    break;
                }
            }
            return java.time.YearMonth.of(year, month);
        }
        return fallback;
    }

    public ResumeEducation toEducationEntity(ParsedEducation parsedEducation) {
        String inst = parsedEducation.getInstitution();
        String deg = parsedEducation.getDegree();
        return ResumeEducation.builder()
                .institution(inst)
                .degree(deg)
                .fieldOfStudy(parsedEducation.getFieldOfStudy())
                .cgpa(parsedEducation.getCgpa())
                .startDate(parsedEducation.getStartDate())
                .endDate(parsedEducation.getEndDate())
                .normalizedInstitution(educationNormalizer.normalize(inst))
                .normalizedDegree(degreeNormalizer.normalize(deg))
                .build();
    }

    public ResumeCertification toCertificationEntity(ParsedCertification parsedCertification) {
        List<String> normalizedTechs = new ArrayList<>();
        if (parsedCertification.getTechnologies() != null) {
            for (String tech : parsedCertification.getTechnologies()) {
                if (tech != null && !tech.trim().isEmpty()) {
                    normalizedTechs.add(skillNormalizer.normalize(tech.trim()));
                }
            }
        }

        String name = parsedCertification.getName();
        return ResumeCertification.builder()
                .name(certificationNormalizer.normalize(name))
                .issuer(parsedCertification.getIssuer())
                .date(parsedCertification.getDate())
                .technologies(normalizedTechs)
                .build();
    }

    public ResumeLink toLinkEntity(ParsedLink parsedLink) {
        return ResumeLink.builder()
                .label(parsedLink.getLabel())
                .url(parsedLink.getUrl())
                .build();
    }
}
