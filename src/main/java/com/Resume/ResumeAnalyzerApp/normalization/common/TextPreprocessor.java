package com.Resume.ResumeAnalyzerApp.normalization.common;

public class TextPreprocessor {

    public static String preprocess(String text) {
        if (text == null) {
            return "";
        }

        String normalized = text.trim().toLowerCase();
        // Remove markdown formatting and common enclosing punctuation
        normalized = normalized.replaceAll("[`*_#:()\\[\\]{}]", "");
        // Convert non-alphanumeric (except '&' or '+') to space
        normalized = normalized.replaceAll("[\\p{Punct}&&[^&+]]+", " ");
        normalized = normalized.replace("&", " and ");
        // Collapse whitespace
        return normalized.replaceAll("\\s+", " ").trim();
    }
}
