package com.Resume.ResumeAnalyzerApp.parser.util;

import com.Resume.ResumeAnalyzerApp.parser.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import com.Resume.ResumeAnalyzerApp.normalization.section.ResumeSectionType;
import java.util.Optional;


@Component
@RequiredArgsConstructor
public class ResumeMerger {
    private final ObjectMapper objectMapper;

    public void merge(ResumeSectionType sectionType, String json, ParsedResume resume) throws IOException {
        if (sectionType == null || json == null || json.isBlank()) {
            return;
        }

        try {
            switch (sectionType) {
                case SUMMARY -> mergeSummary(json, resume);
                case EDUCATION -> mergeEducation(json, resume);
                case EXPERIENCE -> mergeExperience(json, resume);
                case PROJECTS -> mergeProjects(json, resume);
                case SKILLS -> mergeSkills(json, resume);
                case SOFT_SKILLS -> mergeSoftSkills(json, resume);
                case CERTIFICATIONS -> mergeCertifications(json, resume);
                case LINKS -> mergeLinks(json, resume);
                case CODING_PROFILES -> mergeCodingProfiles(json, resume);
                case ACHIEVEMENTS -> mergeAchievements(json, resume);
                case EXTRACURRICULAR_ACTIVITIES -> mergeExtracurricular(json, resume);
                default -> System.out.println("Skipping section : " + sectionType);
            }
        } catch (Exception e) {
            System.err.println("Warning: Failed to parse JSON for section " + sectionType + ": " + e.getMessage());
        }
    }

    public void merge(String sectionName, String json, ParsedResume resume) throws IOException {
        if (sectionName == null || json == null || json.isBlank()) {
            return;
        }
        Optional<ResumeSectionType> type = ResumeSectionType.fromCanonicalName(sectionName);
        if (type.isPresent()) {
            merge(type.get(), json, resume);
        } else {
            System.out.println("Skipping section : " + sectionName);
        }
    }

    private void mergeSummary(String json, ParsedResume resume) throws IOException {
        ParsedSummary payload = objectMapper.readValue(json, ParsedSummary.class);
        if (payload != null) {
            String summary = payload.getSummary() != null ? payload.getSummary().trim() : "";
            if (!summary.isBlank()) {
                if (resume.getSummary() == null || resume.getSummary().isBlank()) {
                    resume.setSummary(summary);
                } else if (!normalizeValue(resume.getSummary()).contains(normalizeValue(summary))) {
                    resume.setSummary(resume.getSummary() + " " + summary);
                }
            }
            if (payload.getTechnologies() != null && !payload.getTechnologies().isEmpty()) {
                if (resume.getSummaryTechnologies() == null) {
                    resume.setSummaryTechnologies(new ArrayList<>());
                }
                resume.getSummaryTechnologies().addAll(payload.getTechnologies());
            }
        }
    }
    private void mergeEducation(String json, ParsedResume resume) throws IOException {
        List<ParsedEducation> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedEducation>>() {});
        if (resume.getEducation() == null || resume.getEducation().isEmpty()) {
            resume.setEducation(parsed);
        } else {
            resume.setEducation(mergeUnique(resume.getEducation(), parsed, this::normalizeEducation));
        }
    }

    private void mergeExperience(String json, ParsedResume resume) throws IOException {
        List<ParsedExperience> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedExperience>>() {});
        if (parsed != null) {
            for (ParsedExperience exp : parsed) {
                Double calculated = calculateYearsOfExperience(exp.getStartDate(), exp.getEndDate());
                if (calculated > 0.0) {
                    exp.setYearsOfExperience(calculated);
                } else if (exp.getYearsOfExperience() == null) {
                    exp.setYearsOfExperience(0.0);
                }
            }
        }
        if (resume.getExperiences() == null || resume.getExperiences().isEmpty()) {
            resume.setExperiences(parsed);
        } else {
            resume.setExperiences(mergeUnique(resume.getExperiences(), parsed, this::normalizeExperience));
        }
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

    private void mergeProjects(String json, ParsedResume resume) throws IOException {
        List<ParsedProject> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedProject>>() {});
        if (resume.getProjects() == null || resume.getProjects().isEmpty()) {
            resume.setProjects(parsed);
        } else {
            resume.setProjects(mergeUnique(resume.getProjects(), parsed, this::normalizeProject));
        }
    }

    private void mergeSkills(String json, ParsedResume resume) throws IOException {
        List<ParsedSkill> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedSkill>>() {});
        if (resume.getSkills() == null || resume.getSkills().isEmpty()) {
            resume.setSkills(parsed);
        } else {
            resume.setSkills(mergeUnique(resume.getSkills(), parsed, this::normalizeSkill));
        }
    }

    private void mergeSoftSkills(String json, ParsedResume resume) throws IOException {
        List<String> parsed = objectMapper.readValue(json, new TypeReference<List<String>>() {});
        List<String> merged = new ArrayList<>();
        if (resume.getSkills() != null) {
            merged.addAll(resume.getSkills().stream().map(ParsedSkill::getName).toList());
        }
        parsed.stream().filter(value -> value != null && !value.isBlank()).forEach(merged::add);
        List<String> distinct = distinctValues(merged);
        resume.setSkills(distinct.stream().map(name -> ParsedSkill.builder().name(name).build()).toList());
    }

    private void mergeCertifications(String json, ParsedResume resume) throws IOException {
        List<ParsedCertification> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedCertification>>() {});
        if (resume.getCertifications() == null || resume.getCertifications().isEmpty()) {
            resume.setCertifications(parsed);
        } else {
            resume.setCertifications(mergeUnique(resume.getCertifications(), parsed, this::normalizeCertification));
        }
    }

    private void mergeLinks(String json, ParsedResume resume) throws IOException {
        List<ParsedLink> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedLink>>() {});
        if (resume.getLinks() == null || resume.getLinks().isEmpty()) {
            resume.setLinks(parsed);
        } else {
            resume.setLinks(mergeUnique(resume.getLinks(), parsed, this::normalizeLink));
        }
    }

    private void mergeCodingProfiles(String json, ParsedResume resume) throws IOException {
        List<ParsedCodingProfile> parsed = objectMapper.readValue(json, new TypeReference<List<ParsedCodingProfile>>() {});
        if (resume.getCodingProfiles() == null || resume.getCodingProfiles().isEmpty()) {
            resume.setCodingProfiles(parsed);
        } else {
            resume.setCodingProfiles(mergeUnique(resume.getCodingProfiles(), parsed, this::normalizeCodingProfile));
        }
    }

    private void mergeAchievements(String json, ParsedResume resume) throws IOException {
        List<String> parsed = parseStringListFromJson(json);
        List<String> filtered = parsed.stream().filter(value -> value != null && !value.isBlank()).map(String::trim).toList();
        if (resume.getAchievements() == null || resume.getAchievements().isEmpty()) {
            resume.setAchievements(distinctValues(filtered));
        } else {
            resume.setAchievements(mergeUnique(resume.getAchievements(), filtered, item -> item));
        }
    }

    private void mergeExtracurricular(String json, ParsedResume resume) throws IOException {
        List<String> parsed = parseStringListFromJson(json);
        List<String> filtered = parsed.stream().filter(value -> value != null && !value.isBlank()).map(String::trim).toList();
        if (resume.getExtracurriculars() == null || resume.getExtracurriculars().isEmpty()) {
            resume.setExtracurriculars(distinctValues(filtered));
        } else {
            resume.setExtracurriculars(mergeUnique(resume.getExtracurriculars(), filtered, item -> item));
        }
    }

    private List<String> parseStringListFromJson(String json) throws IOException {
        var node = objectMapper.readTree(json);
        List<String> results = new ArrayList<>();
        if (node.isArray()) {
            for (var elem : node) {
                if (elem.isTextual()) {
                    results.add(elem.asText());
                } else if (elem.isObject()) {
                    String value = extractPreferredTextFromObject(elem.toString());
                    if (value == null || value.isBlank()) {
                        results.add(elem.toString());
                    } else {
                        results.add(value);
                    }
                } else {
                    results.add(elem.asText());
                }
            }
        } else if (node.isTextual()) {
            results.add(node.asText());
        } else if (node.isObject()) {
            String value = extractPreferredTextFromObject(node.toString());
            if (value == null || value.isBlank()) {
                results.add(node.toString());
            } else {
                results.add(value);
            }
        }
        return results;
    }

    private String extractPreferredTextFromObject(String jsonObject) {
        try {
            var obj = objectMapper.readTree(jsonObject);
            String[] candidateFields = new String[]{"title","name","award","description","institution","issuer","label","summary","achievement","role"};
            for (String field : candidateFields) {
                var f = obj.get(field);
                if (f != null && f.isTextual() && !f.asText().isBlank()) {
                    return f.asText().trim();
                }
            }
            // fallback: concatenate text fields
            StringBuilder sb = new StringBuilder();
            obj.fields().forEachRemaining(entry -> {
                if (entry.getValue().isTextual()) {
                    if (sb.length() > 0) sb.append(" | ");
                    sb.append(entry.getValue().asText().trim());
                }
            });
            return sb.toString();
        } catch (IOException e) {
            return null;
        }
    }

    // private void mergePublications(String json, ParsedResume resume) throws IOException {
    //     List<String> parsed = objectMapper.readValue(json, new TypeReference<List<String>>() {});
    //     List<String> merged = new ArrayList<>();
    //     if (resume.getSummary() != null) {
    //         merged.add(resume.getSummary());
    //     }
    //     parsed.stream().filter(value -> value != null && !value.isBlank()).forEach(merged::add);
    //     resume.setSummary(distinctValues(merged).stream().collect(Collectors.joining(" | ")));
    // }

    // private void mergeLanguages(String json, ParsedResume resume) throws IOException {
    //     List<String> parsed = objectMapper.readValue(json, new TypeReference<List<String>>() {});
    //     List<String> merged = new ArrayList<>();
    //     if (resume.getSummary() != null) {
    //         merged.add(resume.getSummary());
    //     }
    //     parsed.stream().filter(value -> value != null && !value.isBlank()).forEach(merged::add);
    //     resume.setSummary(distinctValues(merged).stream().collect(Collectors.joining(" | ")));
    // }

    // private void mergeInterests(String json, ParsedResume resume) throws IOException {
    //     List<String> parsed = objectMapper.readValue(json, new TypeReference<List<String>>() {});
    //     List<String> merged = new ArrayList<>();
    //     if (resume.getSummary() != null) {
    //         merged.add(resume.getSummary());
    //     }
    //     parsed.stream().filter(value -> value != null && !value.isBlank()).forEach(merged::add);
    //     resume.setSummary(distinctValues(merged).stream().collect(Collectors.joining(" | ")));
    // }

    private <T> List<T> mergeUnique(List<T> existing, List<T> incoming, java.util.function.Function<T, String> keyExtractor) {
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<T> merged = new ArrayList<>();
        for (T item : existing) {
            if (item == null) {
                continue;
            }
            String key = keyExtractor.apply(item);
            if (key != null && !key.isBlank()) {
                seen.add(normalizeValue(key));
                merged.add(item);
            }
        }
        for (T item : incoming) {
            if (item == null) {
                continue;
            }
            String key = keyExtractor.apply(item);
            if (key != null && !key.isBlank() && !seen.contains(normalizeValue(key))) {
                merged.add(item);
                seen.add(normalizeValue(key));
            }
        }
        return merged;
    }

    private String normalizeEducation(ParsedEducation item) {
        return String.join("|", nonEmpty(item.getInstitution()), nonEmpty(item.getDegree()), nonEmpty(item.getFieldOfStudy()));
    }

    private String normalizeExperience(ParsedExperience item) {
        return String.join("|", nonEmpty(item.getCompany()), nonEmpty(item.getRole()), nonEmpty(item.getDescription()));
    }

    private String normalizeProject(ParsedProject item) {
        return String.join("|", nonEmpty(item.getName()), nonEmpty(item.getDescription()));
    }

    private String normalizeSkill(ParsedSkill item) {
        return nonEmpty(item.getName());
    }

    private String normalizeCertification(ParsedCertification item) {
        return String.join("|", nonEmpty(item.getName()), nonEmpty(item.getIssuer()));
    }

    private String normalizeLink(ParsedLink item) {
        return String.join("|", nonEmpty(item.getLabel()), nonEmpty(item.getUrl()));
    }

    private String normalizeCodingProfile(ParsedCodingProfile item) {
        return String.join("|", nonEmpty(item.getPlatform()), nonEmpty(item.getUsername()), nonEmpty(item.getProfileUrl()));
    }

    private String normalizeValue(String value) {
        return value == null ? "" : value.toLowerCase().replaceAll("[^a-z0-9]+", "").trim();
    }

    private List<String> distinctValues(List<String> values) {
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            String normalized = normalizeValue(value);
            if (!seen.contains(normalized)) {
                seen.add(normalized);
                result.add(value.trim());
            }
        }
        return result;
    }

    private String nonEmpty(String value) {
        return value == null ? "" : value.trim();
    }

}