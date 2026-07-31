package com.Resume.ResumeAnalyzerApp.matching.dto;

public enum MatchLevel {
    EXCELLENT_MATCH,
    STRONG_MATCH,
    MODERATE_MATCH,
    WEAK_MATCH,
    LOW_MATCH;

    public static MatchLevel fromScore(double score) {
        if (score >= 90.0) {
            return EXCELLENT_MATCH;
        } else if (score >= 75.0) {
            return STRONG_MATCH;
        } else if (score >= 60.0) {
            return MODERATE_MATCH;
        } else if (score >= 40.0) {
            return WEAK_MATCH;
        } else {
            return LOW_MATCH;
        }
    }
}
