package com.Resume.ResumeAnalyzerApp.jobdescription.service;

import com.Resume.ResumeAnalyzerApp.ai.service.AIService;
import com.Resume.ResumeAnalyzerApp.jobdescription.model.ParsedJobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.prompt.JobDescriptionPromptBuilder;
import com.Resume.ResumeAnalyzerApp.parser.util.JsonCleaner;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class JobDescriptionParserServiceImpl implements JobDescriptionParserService {

    private final JobDescriptionPromptBuilder promptBuilder;
    private final AIService aiService;
    private final JsonCleaner jsonCleaner;
    private final ObjectMapper objectMapper;

    @Override
    public ParsedJobDescription parse(String jdText) throws IOException {
        if (jdText == null || jdText.isBlank()) {
            return new ParsedJobDescription();
        }

        String prompt = promptBuilder.buildPrompt(jdText);
        String response = aiService.generate("jd", prompt);
        String cleanedJson = jsonCleaner.clean(response);

        return objectMapper.readValue(cleanedJson, ParsedJobDescription.class);
    }
}
