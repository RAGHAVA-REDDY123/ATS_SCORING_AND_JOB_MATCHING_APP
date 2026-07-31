package com.Resume.ResumeAnalyzerApp.parser.service;

import java.io.File;
import java.io.IOException;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;

public interface ResumeParserService {
    ParsedResume parse(File pdfFile) throws IOException;
}
