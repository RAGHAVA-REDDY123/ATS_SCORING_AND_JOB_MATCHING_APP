package com.Resume.ResumeAnalyzerApp.resume.service;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;

public interface ResumePersistenceService {
    Resume saveParsedResume(Long resumeId, ParsedResume parsedResume);
}
