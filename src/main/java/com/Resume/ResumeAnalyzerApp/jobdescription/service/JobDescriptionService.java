package com.Resume.ResumeAnalyzerApp.jobdescription.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;

import java.io.IOException;
import java.util.List;

public interface JobDescriptionService {
    JobDescription parseAndSave(String jdText) throws IOException;
    JobDescription getById(Long id);
    List<JobDescription> getAll();
}
