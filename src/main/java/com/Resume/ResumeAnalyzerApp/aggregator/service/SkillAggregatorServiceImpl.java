package com.Resume.ResumeAnalyzerApp.aggregator.service;

import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import com.Resume.ResumeAnalyzerApp.normalization.service.SkillNormalizer;
import com.Resume.ResumeAnalyzerApp.parser.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SkillAggregatorServiceImpl implements SkillAggregatorService {

    private final AliasLoader aliasLoader;
    private final SkillNormalizer skillNormalizer;

    @Override
    public Set<String> aggregateSkills(ParsedResume parsedResume) {
        if (parsedResume == null) {
            return Collections.emptySet();
        }

        Set<String> rawSkills = new LinkedHashSet<>();

        // 1. Technical Skills section
        if (parsedResume.getSkills() != null) {
            for (ParsedSkill skill : parsedResume.getSkills()) {
                if (skill.getName() != null) {
                    rawSkills.add(skill.getName());
                }
            }
        }

        // 2. Summary Technologies & Text
        if (parsedResume.getSummaryTechnologies() != null) {
            rawSkills.addAll(parsedResume.getSummaryTechnologies());
        }
        scanText(parsedResume.getSummary(), rawSkills);

        // 3. Experience Technologies & Text
        if (parsedResume.getExperiences() != null) {
            for (ParsedExperience exp : parsedResume.getExperiences()) {
                if (exp.getTechnologies() != null) {
                    rawSkills.addAll(exp.getTechnologies());
                }
                scanText(exp.getRole(), rawSkills);
                scanText(exp.getCompany(), rawSkills);
                scanText(exp.getDescription(), rawSkills);
            }
        }

        // 4. Projects Technologies & Text
        if (parsedResume.getProjects() != null) {
            for (ParsedProject proj : parsedResume.getProjects()) {
                if (proj.getTechnologies() != null) {
                    rawSkills.addAll(proj.getTechnologies());
                }
                scanText(proj.getName(), rawSkills);
                scanText(proj.getDescription(), rawSkills);
                if (proj.getFeatures() != null) {
                    for (String f : proj.getFeatures()) {
                        scanText(f, rawSkills);
                    }
                }
                if (proj.getKeywords() != null) {
                    for (String kw : proj.getKeywords()) {
                        scanText(kw, rawSkills);
                    }
                }
            }
        }

        // 5. Certifications Technologies & Text
        if (parsedResume.getCertifications() != null) {
            for (ParsedCertification cert : parsedResume.getCertifications()) {
                if (cert.getTechnologies() != null) {
                    rawSkills.addAll(cert.getTechnologies());
                }
                scanText(cert.getName(), rawSkills);
                scanText(cert.getIssuer(), rawSkills);
            }
        }

        // 6. Coding Profiles
        if (parsedResume.getCodingProfiles() != null) {
            for (ParsedCodingProfile profile : parsedResume.getCodingProfiles()) {
                scanText(profile.getPlatform(), rawSkills);
            }
        }

        // 7. Achievements
        if (parsedResume.getAchievements() != null) {
            for (String achievement : parsedResume.getAchievements()) {
                scanText(achievement, rawSkills);
            }
        }

        // Clean, normalize and deduplicate
        Set<String> canonicalSkills = new LinkedHashSet<>();
        for (String raw : rawSkills) {
            if (raw == null || raw.trim().isBlank()) {
                continue;
            }
            String normalized = skillNormalizer.normalize(raw.trim());
            if (isValidSkill(normalized)) {
                canonicalSkills.add(normalized);
            }
        }

        return canonicalSkills;
    }

    private void scanText(String text, Set<String> output) {
        if (text == null || text.isBlank()) {
            return;
        }

        String cleanText = " " + text.toLowerCase().replaceAll("[^a-z0-9\\+\\#\\-\\.]", " ").replaceAll("\\s+", " ") + " ";

        scanAliasDictionary(cleanText, aliasLoader.getAliasMap("skills"), output);
        scanAliasDictionary(cleanText, aliasLoader.getAliasMap("technologies"), output);
    }

    private void scanAliasDictionary(String cleanText, Map<String, String> aliasMap, Set<String> output) {
        for (Map.Entry<String, String> entry : aliasMap.entrySet()) {
            String alias = entry.getKey();
            String canonical = entry.getValue();

            String target = " " + alias + " ";
            if (cleanText.contains(target)) {
                output.add(canonical);
            }
        }
    }

    private boolean isValidSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return false;
        }
        String trim = skill.trim();
        if (trim.length() == 1) {
            return trim.equalsIgnoreCase("c") || trim.equalsIgnoreCase("r");
        }
        return trim.matches(".*[a-zA-Z].*");
    }
}
