package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;

public interface JobSectionMatcher<T> {
    T match(Resume resume, JobDescription jobDescription);
}
