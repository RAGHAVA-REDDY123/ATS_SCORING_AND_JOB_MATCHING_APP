package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobTechnology;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProjectTechnologyMatcher {

    public static class MatchResult {
        public List<String> matchedTechnologies = new ArrayList<>();
        public Double score = null;
        public boolean applicable = false;
    }

    public MatchResult match(ResumeProject project, JobDescription jd) {
        MatchResult result = new MatchResult();

        Set<String> jdTechs = new LinkedHashSet<>();
        Map<String, String> originalNames = new HashMap<>();

        if (jd != null && jd.getTechnologies() != null) {
            for (JobTechnology t : jd.getTechnologies()) {
                if (t.getName() != null && !t.getName().trim().isEmpty()) {
                    String norm = t.getName().trim().toLowerCase();
                    jdTechs.add(norm);
                    originalNames.put(norm, t.getName().trim());
                }
            }
        }

        if (jdTechs.isEmpty()) {
            result.applicable = false;
            result.score = null;
            return result;
        }

        result.applicable = true;

        Set<String> projTechs = new HashSet<>();
        if (project != null && project.getTechnologies() != null) {
            for (String t : project.getTechnologies()) {
                if (t != null && !t.trim().isEmpty()) {
                    projTechs.add(t.trim().toLowerCase());
                }
            }
        }

        for (String target : jdTechs) {
            String origName = originalNames.get(target);
            if (projTechs.contains(target)) {
                result.matchedTechnologies.add(origName);
            }
        }

        double matchedCount = result.matchedTechnologies.size();
        result.score = (matchedCount / jdTechs.size()) * 100.0;
        return result;
    }
}
