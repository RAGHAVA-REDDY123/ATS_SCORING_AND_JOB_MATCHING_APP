package com.Resume.ResumeAnalyzerApp.normalization.section;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum ResumeSectionType {

    SUMMARY("Summary"),
    EDUCATION("Education"),
    EXPERIENCE("Experience"),
    PROJECTS("Projects"),
    SKILLS("Skills"),
    SOFT_SKILLS("Soft Skills"),
    CERTIFICATIONS("Certifications"),
    LINKS("Links"),
    CODING_PROFILES("Coding Profiles"),
    ACHIEVEMENTS("Achievements"),
    EXTRACURRICULAR_ACTIVITIES("Extracurricular Activities"),
    PUBLICATIONS("Publications"),
    LANGUAGES("Languages"),
    INTERESTS("Interests"),
    PERSONAL_INFORMATION("Personal Information");

    private final String canonicalName;

    ResumeSectionType(String canonicalName) {
        this.canonicalName = canonicalName;
    }

    public static Optional<ResumeSectionType> fromCanonicalName(String canonicalName) {
        if (canonicalName == null || canonicalName.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(t -> t.getCanonicalName().equalsIgnoreCase(canonicalName.trim()))
                .findFirst();
    }
}
