package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobPreferredSkill;
import com.Resume.ResumeAnalyzerApp.matching.dto.SkillMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobRequiredSkill;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SkillMatcher implements JobSectionMatcher<SkillMatchResult> {

    @Override
    public SkillMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return SkillMatchResult.builder()
                    .matchedRequired(Collections.emptyList())
                    .missingRequired(Collections.emptyList())
                    .matchedPreferred(Collections.emptyList())
                    .missingPreferred(Collections.emptyList())
                    .matched(Collections.emptyList())
                    .missing(Collections.emptyList())
                    .extra(Collections.emptyList())
                    .score(0.0)
                    .build();
        }

        // Get JD required skills
        List<String> jdRequired = jobDescription.getRequiredSkills() != null 
                ? jobDescription.getRequiredSkills().stream().map(JobRequiredSkill::getName).filter(Objects::nonNull).map(String::trim).toList() 
                : Collections.emptyList();

        // Get JD preferred skills
        List<String> jdPreferred = jobDescription.getPreferredSkills() != null
                ? jobDescription.getPreferredSkills().stream().map(JobPreferredSkill::getName).filter(Objects::nonNull).map(String::trim).toList()
                : Collections.emptyList();

        // Get resume skills
        List<String> resumeSkills = resume.getSkills() != null
                ? resume.getSkills().stream().map(ResumeSkill::getName).filter(Objects::nonNull).map(String::trim).toList()
                : Collections.emptyList();

        Set<String> resumeSkillsSet = new HashSet<>();
        Set<String> cleanedResumeSkills = new HashSet<>();
        for (String s : resumeSkills) {
            if (s != null) {
                resumeSkillsSet.add(s.toLowerCase().trim());
                cleanedResumeSkills.add(cleanString(s));
            }
        }

        List<String> matchedRequired = new ArrayList<>();
        List<String> missingRequired = new ArrayList<>();
        for (String skill : jdRequired) {
            if (skill == null) continue;
            if (isSkillMatched(skill, resumeSkills, resumeSkillsSet, cleanedResumeSkills)) {
                matchedRequired.add(skill);
            } else {
                missingRequired.add(skill);
            }
        }

        List<String> matchedPreferred = new ArrayList<>();
        List<String> missingPreferred = new ArrayList<>();
        for (String skill : jdPreferred) {
            if (skill == null) continue;
            if (isSkillMatched(skill, resumeSkills, resumeSkillsSet, cleanedResumeSkills)) {
                matchedPreferred.add(skill);
            } else {
                missingPreferred.add(skill);
            }
        }

        List<String> matched = new ArrayList<>(matchedRequired);
        matched.addAll(matchedPreferred);

        List<String> missing = new ArrayList<>(missingRequired);
        missing.addAll(missingPreferred);

        // Find extra candidate skills not in required or preferred
        List<String> extra = new ArrayList<>();
        Set<String> allJdSkillsCleaned = new HashSet<>();
        for (String req : jdRequired) {
            if (req != null) allJdSkillsCleaned.add(cleanString(req));
        }
        for (String pref : jdPreferred) {
            if (pref != null) allJdSkillsCleaned.add(cleanString(pref));
        }

        for (String skill : resumeSkills) {
            if (skill == null) continue;
            String cleanRes = cleanString(skill);
            boolean isMatchedWithAnyJd = false;

            for (String req : jdRequired) {
                if (req != null && isTokenSubstringMatch(cleanRes, cleanString(req))) {
                    isMatchedWithAnyJd = true;
                    break;
                }
            }
            if (!isMatchedWithAnyJd) {
                for (String pref : jdPreferred) {
                    if (pref != null && isTokenSubstringMatch(cleanRes, cleanString(pref))) {
                        isMatchedWithAnyJd = true;
                        break;
                    }
                }
            }

            if (!isMatchedWithAnyJd) {
                extra.add(skill);
            }
        }

        // Score calculation
        double score = 100.0;
        int reqSize = jdRequired.size();
        int prefSize = jdPreferred.size();

        if (reqSize > 0 && prefSize > 0) {
            double reqScore = ((double) matchedRequired.size() / reqSize) * 100.0;
            double prefScore = ((double) matchedPreferred.size() / prefSize) * 100.0;
            score = (reqScore * 0.75) + (prefScore * 0.25);
        } else if (reqSize > 0) {
            score = ((double) matchedRequired.size() / reqSize) * 100.0;
        } else if (prefSize > 0) {
            score = ((double) matchedPreferred.size() / prefSize) * 100.0;
        }

        return SkillMatchResult.builder()
                .matchedRequired(matchedRequired)
                .missingRequired(missingRequired)
                .matchedPreferred(matchedPreferred)
                .missingPreferred(missingPreferred)
                .matched(matched)
                .missing(missing)
                .extra(extra)
                .score(score)
                .build();
    }

    private boolean isSkillMatched(String skill, List<String> resumeSkills, Set<String> resumeSkillsSet, Set<String> cleanedResumeSkills) {
        String lowerSkill = skill.toLowerCase().trim();
        String cleanSkill = cleanString(skill);

        // 1. Exact match
        if (resumeSkillsSet.contains(lowerSkill)) {
            return true;
        }
        // 2. Cleaned match
        if (cleanedResumeSkills.contains(cleanSkill)) {
            return true;
        }
        // 3. Token match / safe substring match
        for (String res : resumeSkills) {
            if (res == null) continue;
            String cleanRes = cleanString(res);
            if (isTokenSubstringMatch(cleanSkill, cleanRes)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTokenSubstringMatch(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isBlank() || s2.isBlank()) return false;
        if (s1.equals(s2)) return true;

        // Prevent false positive matches for known distinct prefix extensions (Java vs JavaScript, Git vs GitHub, C vs C++)
        if ((s1.equals("java") && s2.startsWith("javascript")) || (s2.equals("java") && s1.startsWith("javascript"))) return false;
        if ((s1.equals("git") && s2.startsWith("github")) || (s2.equals("git") && s1.startsWith("github"))) return false;
        if ((s1.equals("c") && s2.startsWith("cpp")) || (s2.equals("c") && s1.startsWith("cpp"))) return false;

        int minLen = Math.min(s1.length(), s2.length());
        int maxLen = Math.max(s1.length(), s2.length());
        if (minLen < 5) {
            return false;
        }
        double lengthRatio = (double) minLen / maxLen;
        if (lengthRatio < 0.6) {
            return false;
        }
        return s1.contains(s2) || s2.contains(s1);
    }

    private String cleanString(String s) {
        if (s == null) return "";
        return s.toLowerCase().replaceAll("[^a-z0-9]", "").trim();
    }
}
