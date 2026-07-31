package com.Resume.ResumeAnalyzerApp.normalization.service;

import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EducationNormalizer {

    private final AliasLoader aliasLoader;
    private final FuzzyMatcher fuzzyMatcher;

    public String normalize(String value) {
        if (value == null || value.trim().isBlank()) {
            return "";
        }

        String cleaned = value.trim().replaceAll("\\s+", " ");
        System.out.println("Cleaned: " + cleaned);
        String match = fuzzyMatcher.findBestMatch(cleaned, aliasLoader.getAliasMap("education"));
        System.out.println("Match: " + match);
        return match != null ? match : cleaned;
    }
}

