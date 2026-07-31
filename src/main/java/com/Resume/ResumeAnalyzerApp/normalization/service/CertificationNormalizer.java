package com.Resume.ResumeAnalyzerApp.normalization.service;

import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CertificationNormalizer {

    private final AliasLoader aliasLoader;
    private final FuzzyMatcher fuzzyMatcher;

    public String normalize(String value) {
        if (value == null || value.trim().isBlank()) {
            return "";
        }

        String cleaned = value.trim().replaceAll("\\s+", " ");
        String match = fuzzyMatcher.findBestMatch(cleaned, aliasLoader.getAliasMap("certifications"));
        return match != null ? match : cleaned;
    }
}
