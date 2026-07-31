package com.Resume.ResumeAnalyzerApp.normalization.service;

import com.Resume.ResumeAnalyzerApp.normalization.common.TextPreprocessor;
import com.Resume.ResumeAnalyzerApp.normalization.config.AliasLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NormalizationServiceTest {

    private FuzzyMatcher fuzzyMatcher;

    @Mock
    private AliasLoader aliasLoader;

    private DegreeNormalizer degreeNormalizer;
    private CertificationNormalizer certificationNormalizer;

    @BeforeEach
    void setUp() {
        fuzzyMatcher = new FuzzyMatcher();
        degreeNormalizer = new DegreeNormalizer(aliasLoader, fuzzyMatcher);
        certificationNormalizer = new CertificationNormalizer(aliasLoader, fuzzyMatcher);
    }

    @Test
    @DisplayName("TextPreprocessor should clean markdown, punctuation, and normalize whitespace")
    void shouldPreprocessTextCorrectly() {
        assertEquals("spring boot", TextPreprocessor.preprocess(" **Spring Boot** "));
        assertEquals("rest api", TextPreprocessor.preprocess("REST API"));
        assertEquals("c and c++", TextPreprocessor.preprocess("C & C++"));
    }

    @Test
    @DisplayName("FuzzyMatcher should perform exact alias match after preprocessing")
    void shouldPerformExactAliasMatch() {
        Map<String, String> degreeAliases = new HashMap<>();
        degreeAliases.put("b tech", "Bachelor of Technology");
        degreeAliases.put("btech", "Bachelor of Technology");
        degreeAliases.put("bachelor of technology", "Bachelor of Technology");

        String match = fuzzyMatcher.findBestMatch("B.Tech", degreeAliases);
        assertEquals("Bachelor of Technology", match);
    }

    @Test
    @DisplayName("FuzzyMatcher should perform fuzzy Jaro-Winkler match above similarity threshold")
    void shouldPerformFuzzyMatchAboveThreshold() {
        Map<String, String> certAliases = new HashMap<>();
        certAliases.put("aws certified solutions architect", "AWS Certified Solutions Architect");

        String match = fuzzyMatcher.findBestMatch("AWS Certified Solution Architect", certAliases, 0.85);
        assertEquals("AWS Certified Solutions Architect", match);
    }

    @Test
    @DisplayName("DegreeNormalizer should return normalized degree when match exists")
    void shouldNormalizeDegreeWhenMatchExists() {
        Map<String, String> degreeAliases = new HashMap<>();
        degreeAliases.put("b tech", "Bachelor of Technology");
        when(aliasLoader.getAliasMap("degrees")).thenReturn(degreeAliases);

        String result = degreeNormalizer.normalize("B.Tech");
        assertEquals("Bachelor of Technology", result);
    }

    @Test
    @DisplayName("CertificationNormalizer should return normalized certification when match exists")
    void shouldNormalizeCertificationWhenMatchExists() {
        Map<String, String> certAliases = new HashMap<>();
        certAliases.put("aws certified developer", "AWS Certified Developer - Associate");
        when(aliasLoader.getAliasMap("certifications")).thenReturn(certAliases);

        String result = certificationNormalizer.normalize("AWS Certified Developer");
        assertEquals("AWS Certified Developer - Associate", result);
    }

    @Test
    @DisplayName("FuzzyMatcher should return null for short inputs under length 3 to prevent false positive matches")
    void shouldPreventFuzzyMatchingForShortInputs() {
        Map<String, String> aliases = new HashMap<>();
        aliases.put("java", "Java");

        String match = fuzzyMatcher.findBestMatch("C", aliases);
        assertNull(match);
    }
}
