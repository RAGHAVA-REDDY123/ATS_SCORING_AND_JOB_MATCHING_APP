package com.Resume.ResumeAnalyzerApp.ai.service;

import java.io.IOException;

public interface AIService
{
    String generate(String prompt) throws IOException;
    String generate(String task, String prompt) throws IOException;
}