package com.Resume.ResumeAnalyzerApp.normalization.section;

import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import com.Resume.ResumeAnalyzerApp.normalization.service.FuzzyMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SectionHeaderNormalizer {

    private final AliasLoader aliasLoader;
    private final FuzzyMatcher fuzzyMatcher;

    @Value("${normalization.section-threshold:0.85}")
    private double sectionThreshold;

    public Optional<ResumeSectionType> normalize(String rawHeader) {
        if (rawHeader == null || rawHeader.isBlank()) {
            return Optional.empty();
        }

        Map<String, String> sectionAliasMap = aliasLoader.getAliasMap("section-headers");

        // 1. Exact & Fuzzy Lookup via FuzzyMatcher (handles exact lookup internally first)
        String canonicalName = fuzzyMatcher.findBestMatch(rawHeader, sectionAliasMap, sectionThreshold);

        if (canonicalName != null) {
            Optional<ResumeSectionType> sectionType = ResumeSectionType.fromCanonicalName(canonicalName);
            if (sectionType.isPresent()) {
                log.debug("Normalized raw header '{}' -> '{}'", rawHeader, sectionType.get());
                return sectionType;
            }
        }

        log.debug("Could not normalize raw section header: '{}'", rawHeader);
        return Optional.empty();
    }
}
