package com.Resume.ResumeAnalyzerApp.parser.util;

import org.springframework.stereotype.Component;

@Component
public class JsonCleaner {

    public String clean(String response) {
        if (response == null || response.isBlank()) {
            return "{}";
        }

        String cleaned = response.trim();
        cleaned = cleaned.replace("```json", "").replace("```", "").trim();

        int firstBrace = cleaned.indexOf('{');
        int firstBracket = cleaned.indexOf('[');

        if (firstBrace == -1 && firstBracket == -1) {
            // No JSON structure found in response (e.g. LLM returned conversational English starting with 'I')
            return "{}";
        }

        int start;
        boolean isArray;
        if (firstBrace != -1 && firstBracket != -1) {
            if (firstBrace < firstBracket) {
                start = firstBrace;
                isArray = false;
            } else {
                start = firstBracket;
                isArray = true;
            }
        } else if (firstBrace != -1) {
            start = firstBrace;
            isArray = false;
        } else {
            start = firstBracket;
            isArray = true;
        }

        int end = isArray ? cleaned.lastIndexOf(']') : cleaned.lastIndexOf('}');
        if (end != -1 && end > start) {
            cleaned = cleaned.substring(start, end + 1);
        } else {
            cleaned = cleaned.substring(start);
        }

        return cleaned.trim();
    }
}
