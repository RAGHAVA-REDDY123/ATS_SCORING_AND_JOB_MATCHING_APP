package com.Resume.ResumeAnalyzerApp.normalization.service;

import com.Resume.ResumeAnalyzerApp.normalization.common.TextPreprocessor;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FuzzyMatcher {

    private final JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();

    @Value("${normalization.similarity-threshold:0.85}")
    private double defaultThreshold;

    public String findBestMatch(String value, Map<String, String> aliasMap) {
        return findBestMatch(value, aliasMap, defaultThreshold);
    }

    public String findBestMatch(String value, Map<String, String> aliasMap, double minThreshold) {
        if (value == null || value.isBlank() || aliasMap == null || aliasMap.isEmpty()) {
            return null;
        }

        String preprocessedTarget = TextPreprocessor.preprocess(value);
        if (preprocessedTarget.isBlank()) {
            return null;
        }

        // 1. Exact Lookup in preprocessed alias map
        if (aliasMap.containsKey(preprocessedTarget)) {
            return aliasMap.get(preprocessedTarget);
        }

        // Guard against short tokens for fuzzy matching (e.g. "C", "R", "Go", "Java" vs "JavaScript")
        if (preprocessedTarget.length() < 3) {
            return null;
        }

        // 2. Fuzzy Lookup against known alias keys ONLY
        String bestKey = null;
        double maxScore = -1.0;

        for (String key : aliasMap.keySet()) {
            // Skip short keys or keys with large length disparity to avoid false matches (e.g. Java vs JavaScript, Git vs GitHub)
            if (key.length() < 3) {
                continue;
            }

            int minLen = Math.min(preprocessedTarget.length(), key.length());
            int maxLen = Math.max(preprocessedTarget.length(), key.length());
            double lengthRatio = (double) minLen / maxLen;
            if (lengthRatio < 0.65) {
                continue;
            }

            double score = similarity.apply(preprocessedTarget, key);
            if (score > maxScore) {
                maxScore = score;
                bestKey = key;
            }
        }

        if (maxScore >= minThreshold && bestKey != null) {
            return aliasMap.get(bestKey);
        }

        return null;
    }
}
