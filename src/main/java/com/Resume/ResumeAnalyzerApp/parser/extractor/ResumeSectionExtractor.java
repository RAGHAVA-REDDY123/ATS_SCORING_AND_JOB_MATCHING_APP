package com.Resume.ResumeAnalyzerApp.parser.extractor;

import com.Resume.ResumeAnalyzerApp.normalization.section.ResumeSectionType;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.Resume.ResumeAnalyzerApp.normalization.section.SectionHeaderNormalizer;

@Component
@RequiredArgsConstructor
public class ResumeSectionExtractor {

    private final SectionHeaderNormalizer sectionHeaderNormalizer;

    public LinkedHashMap<ResumeSectionType, Integer> getSectionPositions(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            return new LinkedHashMap<>();
        }

        String normalizedText = normalizeText(resumeText);
        LinkedHashMap<ResumeSectionType, Integer> sections = new LinkedHashMap<>();

        String[] lines = normalizedText.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isBlank()) {
                continue;
            }

            Optional<ResumeSectionType> sectionType = sectionHeaderNormalizer.normalize(line);
            if (sectionType.isPresent()) {
                sections.put(sectionType.get(), i);
            }
        }

        return sortByOrder(sections);
    }

    public LinkedHashMap<ResumeSectionType, String> extractSections(String resumeText, LinkedHashMap<ResumeSectionType, Integer> positions) {
        LinkedHashMap<ResumeSectionType, String> sectionData = new LinkedHashMap<>();
        if (resumeText == null || resumeText.isBlank()) {
            return sectionData;
        }

        String normalizedText = normalizeText(resumeText);
        List<Map.Entry<ResumeSectionType, Integer>> entries = new ArrayList<>(positions.entrySet());

        for (int i = 0; i < entries.size(); i++) {
            ResumeSectionType sectionType = entries.get(i).getKey();
            int start = entries.get(i).getValue();
            int end = i == entries.size() - 1 ? normalizedText.split("\\R").length : entries.get(i + 1).getValue();

            List<String> lines = new ArrayList<>(List.of(normalizedText.split("\\R")));
            StringBuilder builder = new StringBuilder();
            for (int lineIndex = start + 1; lineIndex < end; lineIndex++) {
                if (lineIndex < lines.size()) {
                    builder.append(lines.get(lineIndex)).append(System.lineSeparator());
                }
            }

            sectionData.put(sectionType, builder.toString().trim());
        }

        return sectionData;
    }

    private LinkedHashMap<ResumeSectionType, Integer> sortByOrder(LinkedHashMap<ResumeSectionType, Integer> sections) {
        List<Map.Entry<ResumeSectionType, Integer>> list = new ArrayList<>(sections.entrySet());
        list.sort(Map.Entry.comparingByValue());

        LinkedHashMap<ResumeSectionType, Integer> ordered = new LinkedHashMap<>();
        for (Map.Entry<ResumeSectionType, Integer> entry : list) {
            ordered.put(entry.getKey(), entry.getValue());
        }
        return ordered;
    }

    private String normalizeText(String text) {
        return text.replace("\r\n", "\n").replace("\r", "\n");
    }
}
