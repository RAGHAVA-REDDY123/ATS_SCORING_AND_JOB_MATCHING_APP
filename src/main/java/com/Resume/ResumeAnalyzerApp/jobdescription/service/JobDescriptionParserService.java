package com.Resume.ResumeAnalyzerApp.jobdescription.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.model.ParsedJobDescription;

import java.io.IOException;

public interface JobDescriptionParserService {
    ParsedJobDescription parse(String jdText) throws IOException;
}
