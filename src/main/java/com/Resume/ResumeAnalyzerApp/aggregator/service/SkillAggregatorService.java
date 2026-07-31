package com.Resume.ResumeAnalyzerApp.aggregator.service;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import java.util.Set;

public interface SkillAggregatorService {
    Set<String> aggregateSkills(ParsedResume parsedResume);
}



