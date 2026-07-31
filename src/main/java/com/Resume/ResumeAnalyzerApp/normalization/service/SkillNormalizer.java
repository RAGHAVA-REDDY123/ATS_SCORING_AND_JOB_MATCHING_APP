package com.Resume.ResumeAnalyzerApp.normalization.service;

import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class SkillNormalizer {

    private final AliasLoader aliasLoader;
    private final FuzzyMatcher fuzzyMatcher;

    @Value("${normalization.similarity-threshold:0.85}")
    private double skillThreshold;

    public String normalize(String value) {
        if (value == null || value.trim().isBlank()) {
            return "";
        }

        String cleanedOriginal = value.trim().replaceAll("\\s+", " ");
        Map<String, String> skillsAliasMap = aliasLoader.getAliasMap("skills");

        // 1. Exact & Fuzzy lookup in skills map
        String match = fuzzyMatcher.findBestMatch(cleanedOriginal, skillsAliasMap, skillThreshold);

        if (match == null) {
            // Fallback check in technologies map if present
            Map<String, String> techAliasMap = aliasLoader.getAliasMap("technologies");
            match = fuzzyMatcher.findBestMatch(cleanedOriginal, techAliasMap, skillThreshold);
        }

        // Return canonical match if found; otherwise preserve cleaned original
        return match != null ? match : cleanedOriginal;
    }
}
