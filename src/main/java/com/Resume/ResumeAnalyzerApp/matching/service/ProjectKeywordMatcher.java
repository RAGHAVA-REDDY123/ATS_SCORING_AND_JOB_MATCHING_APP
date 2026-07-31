package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobKeyword;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeProject;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProjectKeywordMatcher {

    public static class MatchResult {
        public List<String> matchedKeywords = new ArrayList<>();
        public Double score = null;
        public boolean applicable = false;
    }

    public MatchResult match(ResumeProject project, JobDescription jd) {
        MatchResult result = new MatchResult();

        if (jd == null || jd.getKeywords() == null || jd.getKeywords().isEmpty()) {
            result.applicable = false;
            result.score = null;
            return result;
        }

        Set<String> uniqueJdKeywords = new LinkedHashSet<>();
        Map<String, String> originalNames = new HashMap<>();
        for (JobKeyword k : jd.getKeywords()) {
            if (k.getName() != null && !k.getName().trim().isEmpty()) {
                String clean = k.getName().trim().toLowerCase();
                uniqueJdKeywords.add(clean);
                originalNames.put(clean, k.getName().trim());
            }
        }

        if (uniqueJdKeywords.isEmpty()) {
            result.applicable = false;
            result.score = null;
            return result;
        }

        result.applicable = true;

        // Candidate project keywords & text
        Set<String> projectKeywordSet = new HashSet<>();
        if (project != null && project.getKeywords() != null) {
            for (String kw : project.getKeywords()) {
                if (kw != null && !kw.trim().isEmpty()) {
                    projectKeywordSet.add(kw.trim().toLowerCase());
                }
            }
        }

        String name = (project != null && project.getName() != null) ? project.getName().toLowerCase() : "";
        String desc = (project != null && project.getDescription() != null) ? project.getDescription().toLowerCase() : "";
        String text = name + " " + desc;

        for (String target : uniqueJdKeywords) {
            String origName = originalNames.get(target);
            if (projectKeywordSet.contains(target) || text.contains(target)) {
                result.matchedKeywords.add(origName);
            }
        }

        double matchedCount = result.matchedKeywords.size();
        result.score = (matchedCount / uniqueJdKeywords.size()) * 100.0;
        return result;
    }
}
