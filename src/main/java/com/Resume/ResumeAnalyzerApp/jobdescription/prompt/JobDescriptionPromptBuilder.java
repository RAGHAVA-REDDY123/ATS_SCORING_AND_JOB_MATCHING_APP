package com.Resume.ResumeAnalyzerApp.jobdescription.prompt;

import org.springframework.stereotype.Component;

@Component
public class JobDescriptionPromptBuilder {

    public String buildPrompt(String jdText) {
        return """
            Extract structured details from the following Job Description (JD) text.
            Return ONLY valid JSON matching this schema format, with no markdown formatting or extra text.
            
            JSON schema:
            {
              "jobTitle": "String",
              "company": "String",
              "requiredExperience": "String",
              "requiredDegree": "String",
              "requiredField": "String",
              "preferredInstituteGroups": ["String"],
              "requiredSkills": ["String"],
              "preferredSkills": ["String"],
              "softSkills": ["String"],
              "keywords": ["String"],
              "technologies": ["String"],
              "certifications": ["String"],
              "responsibilities": ["String"]
            }
            
            Job Description Text:
            """ + jdText;
    }
}
