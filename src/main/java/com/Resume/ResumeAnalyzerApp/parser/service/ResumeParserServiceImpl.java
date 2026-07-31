package com.Resume.ResumeAnalyzerApp.parser.service;

import com.Resume.ResumeAnalyzerApp.ai.prompt.ResumePromptBuilder;
import com.Resume.ResumeAnalyzerApp.ai.service.AIService;
import com.Resume.ResumeAnalyzerApp.parser.util.JsonCleaner;
import com.Resume.ResumeAnalyzerApp.parser.extractor.PdfTextExtractor;
import com.Resume.ResumeAnalyzerApp.parser.extractor.ResumeSectionExtractor;
import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.parser.util.ResumeMerger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.Resume.ResumeAnalyzerApp.normalization.section.ResumeSectionType;

@Service
@RequiredArgsConstructor
public class ResumeParserServiceImpl implements ResumeParserService {
    private final PdfTextExtractor pdfTextExtractor;
    private final ResumeSectionExtractor resumeSectionExtractor;
    private final ResumePromptBuilder promptBuilder;
    private final AIService aiService;
    private final JsonCleaner jsonCleaner;
    private final ResumeMerger resumeMerger;
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?:\\+?[0-9]{1,3}[-. ]?)?(?:\\(?[0-9]{2,4}\\)?[-. ]?)?[0-9]{3,4}[-. ]?[0-9]{3,4}");

    @Override
    public ParsedResume parse(File pdfFile) throws IOException {
        String resumeText = pdfTextExtractor.extractText(pdfFile);
        LinkedHashMap<ResumeSectionType, Integer> positions = resumeSectionExtractor.getSectionPositions(resumeText);
        LinkedHashMap<ResumeSectionType, String> sections = resumeSectionExtractor.extractSections(resumeText, positions);

        ParsedResume parsedResume = new ParsedResume();
        extratPersonalInfo(parsedResume, resumeText);

        // Execute LLM section extractions sequentially
        for (var entry : sections.entrySet()) {
            ResumeSectionType sectionType = entry.getKey();
            String sectionContent = entry.getValue();

            System.out.println("Parsing Section (Sequential): " + sectionType.getCanonicalName());

            try {
                String prompt = promptBuilder.buildPrompt(sectionType.getCanonicalName(), sectionContent);
                String task = "resume-" + sectionType.getCanonicalName().toLowerCase().replace(" ", "-");
                String response = aiService.generate(task, prompt);
                response = jsonCleaner.clean(response);
                resumeMerger.merge(sectionType, response, parsedResume);
            } catch (Exception e) {
                System.err.println("Error parsing section " + sectionType + ": " + e.getMessage());
            }
        }

        applyFallbackExtraction(parsedResume, resumeText);
        return parsedResume;
    }

    private void applyFallbackExtraction(ParsedResume parsedResume, String resumeText) throws IOException {
        if (parsedResume.getSkills() == null || parsedResume.getSkills().isEmpty()) {
            parseFallbackSection("Skills", resumeText, parsedResume);
        }
        if (parsedResume.getSkills() == null || parsedResume.getSkills().isEmpty()) {
            parseFallbackSection("Soft Skills", resumeText, parsedResume);
        }
        if (parsedResume.getProjects() == null || parsedResume.getProjects().isEmpty()) {
            parseFallbackSection("Projects", resumeText, parsedResume);
        }
        if (parsedResume.getExperiences() == null || parsedResume.getExperiences().isEmpty()) {
            parseFallbackSection("Experience", resumeText, parsedResume);
        }
        if (parsedResume.getEducation() == null || parsedResume.getEducation().isEmpty()) {
            parseFallbackSection("Education", resumeText, parsedResume);
        }
        if (parsedResume.getCertifications() == null || parsedResume.getCertifications().isEmpty()) {
            parseFallbackSection("Certifications", resumeText, parsedResume);
        }
        if (parsedResume.getSummary() == null || parsedResume.getSummary().isBlank()) {
            parseFallbackSection("Summary", resumeText, parsedResume);
        }
        if (parsedResume.getCodingProfiles() == null || parsedResume.getCodingProfiles().isEmpty()) {
            parseFallbackSection("Coding Profiles", resumeText, parsedResume);
        }
        if (parsedResume.getLinks() == null || parsedResume.getLinks().isEmpty()) {
            parseFallbackSection("Links", resumeText, parsedResume);
            
        }
    }

    private void extratPersonalInfo(ParsedResume parsedResume, String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            return;
        }

        if (parsedResume.getName() == null || parsedResume.getName().isBlank()) {
            String name = extractName(resumeText);
            if (name != null && !name.isBlank()) {
                parsedResume.setName(name);
            }
        }

        if (parsedResume.getEmail() == null || parsedResume.getEmail().isBlank()) {
            String email = extractEmail(resumeText);
            if (email != null && !email.isBlank()) {
                parsedResume.setEmail(email);
            }
        }

        if (parsedResume.getPhone() == null || parsedResume.getPhone().isBlank()) {
            String phone = extractPhone(resumeText);
            if (phone != null && !phone.isBlank()) {
                parsedResume.setPhone(phone);
            }
        }
    }

    private String extractEmail(String text) {
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    private String extractPhone(String text) {
        Matcher matcher = PHONE_PATTERN.matcher(text);
        return matcher.find() ? matcher.group().replaceAll("[^0-9+]+", "") : null;
    }

    private String extractName(String text) {
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isBlank()) {
                continue;
            }
            if (EMAIL_PATTERN.matcher(trimmed).find() || PHONE_PATTERN.matcher(trimmed).find()) {
                continue;
            }
            if (trimmed.length() > 2 && trimmed.length() <= 80 && trimmed.matches("^[A-Za-z .,'-]+$")) {
                return trimmed;
            }
        }
        return null;
    }

    private void parseFallbackSection(String sectionName, String resumeText, ParsedResume parsedResume) throws IOException {
        try {
            String prompt = promptBuilder.buildPrompt(sectionName, resumeText);
            String task = "resume-" + sectionName.toLowerCase().replace(" ", "-");
            String response = aiService.generate(task, prompt);
            response = jsonCleaner.clean(response);
            synchronized (parsedResume) {
                resumeMerger.merge(sectionName, response, parsedResume);
            }
        } catch (Exception e) {
            System.err.println("Error parsing fallback section " + sectionName + ": " + e.getMessage());
        }
    }
}