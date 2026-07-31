package com.Resume.ResumeAnalyzerApp.matching.service;

import com.Resume.ResumeAnalyzerApp.matching.dto.EducationMatchResult;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeEducation;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class EducationMatcher implements JobSectionMatcher<EducationMatchResult> {

    @Override
    public EducationMatchResult match(Resume resume, JobDescription jobDescription) {
        if (resume == null || jobDescription == null) {
            return EducationMatchResult.builder()
                    .degreeMatched(false)
                    .fieldMatched(false)
                    .instituteMatched(false)
                    .matchedInstituteGroup("UNKNOWN")
                    .preferredInstituteGroups(Collections.emptyList())
                    .score(0.0)
                    .reason("No candidate or job description data provided.")
                    .build();
        }

        String jdRequiredDegree = jobDescription.getRequiredDegree();
        String jdRequiredField = jobDescription.getRequiredField();
        List<String> jdPreferredGroups = jobDescription.getPreferredInstituteGroups() != null
                ? jobDescription.getPreferredInstituteGroups()
                : Collections.emptyList();

        List<ResumeEducation> candidateEdus = resume.getEducation() != null
                ? resume.getEducation()
                : Collections.emptyList();

        boolean degreeMatched = false;
        boolean fieldMatched = false;
        boolean instituteMatched = false;
        String matchedInstituteGroup = "UNKNOWN";

        // If the JD has no required degree specified, degree match defaults to true
        boolean jdHasDegreeConstraint = jdRequiredDegree != null && !jdRequiredDegree.trim().isEmpty();
        if (!jdHasDegreeConstraint) {
            degreeMatched = true;
        }

        // If the JD has no required field specified, field match defaults to true
        boolean jdHasFieldConstraint = jdRequiredField != null && !jdRequiredField.trim().isEmpty();
        if (!jdHasFieldConstraint) {
            fieldMatched = true;
        }

        boolean jdHasInstitutePreference = !jdPreferredGroups.isEmpty();
        // If the JD has no preferred institute specified, institute match defaults to true
        if (!jdHasInstitutePreference) {
            instituteMatched = true;
        }

        int requiredLevel = getRequiredDegreeLevel(jdRequiredDegree);

        for (ResumeEducation edu : candidateEdus) {
            // A. Match Degree
            if (jdHasDegreeConstraint && edu.getNormalizedDegree() != null) {
                String candidateDeg = edu.getNormalizedDegree();
                int candidateLevel = getCandidateDegreeLevel(candidateDeg);

                if (requiredLevel > 0 && candidateLevel >= requiredLevel) {
                    degreeMatched = true;
                } else {
                    // Fallback to substring matching
                    String cleanJd = jdRequiredDegree.toLowerCase().replaceAll("[^a-z0-9]", "");
                    String cleanCand = candidateDeg.toLowerCase().replaceAll("[^a-z0-9]", "");
                    if (cleanCand.contains(cleanJd) || cleanJd.contains(cleanCand)) {
                        degreeMatched = true;
                    }
                }
            }

            // B. Match Field of Study
            if (jdHasFieldConstraint && edu.getFieldOfStudy() != null) {
                if (isFieldMatched(jdRequiredField, edu.getFieldOfStudy())) {
                    fieldMatched = true;
                }
            }

            // C. Match Institution Group
            if (edu.getNormalizedInstitution() != null) {
                String group = extractGroup(edu.getNormalizedInstitution());
                matchedInstituteGroup = group;

                if (jdHasInstitutePreference) {
                    for (String prefGroup : jdPreferredGroups) {
                        if (group.equalsIgnoreCase(prefGroup.trim())) {
                            instituteMatched = true;
                            break;
                        }
                    }
                }
            }
        }

        // Scoring calculations
        double score = 0.0;
        double degreeScore = degreeMatched ? 40.0 : 0.0;
        double fieldScore = fieldMatched ? 40.0 : 0.0;

        if (jdHasInstitutePreference) {
            double instituteScore = (instituteMatched && !matchedInstituteGroup.equalsIgnoreCase("UNKNOWN")) ? 20.0 : 0.0;
            score = degreeScore + fieldScore + instituteScore;
        } else {
            // Scale out of 80% to 100% when there is no institute preference
            double rawScore = degreeScore + fieldScore;
            score = (rawScore / 80.0) * 100.0;
        }

        String candidateDegreeStr = null;
        String candidateFieldStr = null;
        if (!candidateEdus.isEmpty()) {
            ResumeEducation topEdu = candidateEdus.get(0);
            candidateDegreeStr = topEdu.getNormalizedDegree() != null ? topEdu.getNormalizedDegree() : topEdu.getDegree();
            candidateFieldStr = topEdu.getFieldOfStudy();
        }
        boolean meetsRequirement = degreeMatched && fieldMatched;

        String reason = generateReason(degreeMatched, fieldMatched, jdHasInstitutePreference, instituteMatched);

        return EducationMatchResult.builder()
                .degreeMatched(degreeMatched)
                .fieldMatched(fieldMatched)
                .instituteMatched(instituteMatched)
                .matchedInstituteGroup(matchedInstituteGroup)
                .preferredInstituteGroups(jdPreferredGroups)
                .requiredDegree(jdRequiredDegree)
                .candidateDegree(candidateDegreeStr)
                .requiredField(jdRequiredField)
                .candidateField(candidateFieldStr)
                .meetsRequirement(meetsRequirement)
                .score(score)
                .reason(reason)
                .build();
    }

    private boolean isFieldMatched(String jdField, String candField) {
        if (jdField == null || jdField.isBlank() || candField == null || candField.isBlank()) {
            return false;
        }

        String jdClean = jdField.toLowerCase();
        String candClean = candField.toLowerCase();

        // 1. Direct exact match or clean alphanumeric match
        String jdAlpha = jdClean.replaceAll("[^a-z0-9]", "");
        String candAlpha = candClean.replaceAll("[^a-z0-9]", "");
        if (jdAlpha.equalsIgnoreCase(candAlpha)) {
            return true;
        }

        // 2. Identify discipline categories
        Set<String> jdCategories = getDisciplineCategories(jdClean);
        Set<String> candCategories = getDisciplineCategories(candClean);

        // If both were mapped to categories, check intersection
        if (!jdCategories.isEmpty() && !candCategories.isEmpty()) {
            for (String cat : jdCategories) {
                if (candCategories.contains(cat)) {
                    return true;
                }
            }
            return false;
        }

        // 3. Fallback check for non-categorized fields: strip generic filler words before checking substring
        String jdCore = stripGenericFieldWords(jdClean);
        String candCore = stripGenericFieldWords(candClean);

        if (jdCore.isBlank() || candCore.isBlank()) {
            return false;
        }

        return jdCore.contains(candCore) || candCore.contains(jdCore);
    }

    private Set<String> getDisciplineCategories(String text) {
        Set<String> categories = new HashSet<>();
        if (text == null) return categories;
        String t = " " + text.toLowerCase().replaceAll("[^a-z0-9]", " ") + " ";

        if (t.contains(" mechanical ") || t.contains(" mechatronics ") || t.contains(" automobile ") || t.contains(" automotive ")) {
            categories.add("MECHANICAL");
        }
        if (t.contains(" computer ") || t.contains(" cs ") || t.contains(" cse ") || t.contains(" software ") || t.contains(" it ") || t.contains(" information technology ") || t.contains(" ai ") || t.contains(" ml ") || t.contains(" data science ") || t.contains(" artificial intelligence ")) {
            categories.add("COMPUTER_SCIENCE");
        }
        if (t.contains(" electrical ") || t.contains(" electronics ") || t.contains(" ece ") || t.contains(" eee ") || t.contains(" telecommunication ") || t.contains(" communication ")) {
            categories.add("ELECTRONICS");
        }
        if (t.contains(" civil ") || t.contains(" construction ") || t.contains(" structural ")) {
            categories.add("CIVIL");
        }
        if (t.contains(" chemical ") || t.contains(" petroleum ") || t.contains(" metallurgy ") || t.contains(" materials ")) {
            categories.add("CHEMICAL");
        }
        if (t.contains(" biotech ") || t.contains(" biotechnology ") || t.contains(" biomedical ") || t.contains(" bio ")) {
            categories.add("BIOTECH");
        }
        if (t.contains(" business ") || t.contains(" management ") || t.contains(" finance ") || t.contains(" marketing ") || t.contains(" mba ") || t.contains(" bba ")) {
            categories.add("BUSINESS");
        }
        return categories;
    }

    private String stripGenericFieldWords(String text) {
        if (text == null) return "";
        return text.toLowerCase()
                .replaceAll("\\b(engineering|technology|science|studies|department|degree|bachelor|master|of|and|in|the)\\b", "")
                .replaceAll("[^a-z0-9]", "")
                .trim();
    }

    private int getRequiredDegreeLevel(String degree) {
        if (degree == null || degree.isBlank()) return 0;
        String degLower = degree.toLowerCase();
        int minLevel = 99;
        if (degLower.contains("bachelor") || degLower.contains("bs") || degLower.contains("btech") || degLower.contains("be") || degLower.contains("b.tech") || degLower.contains("b.e")) {
            minLevel = Math.min(minLevel, 1);
        }
        if (degLower.contains("master") || degLower.contains("ms") || degLower.contains("mtech") || degLower.contains("me") || degLower.contains("m.tech") || degLower.contains("m.e")) {
            minLevel = Math.min(minLevel, 2);
        }
        if (degLower.contains("phd") || degLower.contains("doctor") || degLower.contains("philosophy")) {
            minLevel = Math.min(minLevel, 3);
        }
        return minLevel == 99 ? 0 : minLevel;
    }

    private int getCandidateDegreeLevel(String degree) {
        if (degree == null || degree.isBlank()) return 0;
        String degLower = degree.toLowerCase();
        int maxLevel = 0;
        if (degLower.contains("phd") || degLower.contains("doctor") || degLower.contains("philosophy")) {
            maxLevel = Math.max(maxLevel, 3);
        }
        if (degLower.contains("master") || degLower.contains("ms") || degLower.contains("mtech") || degLower.contains("me") || degLower.contains("m.tech") || degLower.contains("m.e")) {
            maxLevel = Math.max(maxLevel, 2);
        }
        if (degLower.contains("bachelor") || degLower.contains("bs") || degLower.contains("btech") || degLower.contains("be") || degLower.contains("b.tech") || degLower.contains("b.e")) {
            maxLevel = Math.max(maxLevel, 1);
        }
        return maxLevel;
    }

    private String extractGroup(String institution) {
        if (institution == null || institution.isBlank()) {
            return "UNKNOWN";
        }

        String upper = institution.toUpperCase();
        if (upper.equals("IIT") || upper.equals("NIT") || upper.equals("IIIT") || upper.equals("BITS")) {
            return upper;
        }
        if (upper.contains("INDIAN INSTITUTE OF TECHNOLOGY") || upper.contains("IIT")) {
            return "IIT";
        }
        if (upper.contains("NATIONAL INSTITUTE OF TECHNOLOGY") || upper.contains("NIT")) {
            return "NIT";
        }
        if (upper.contains("BIRLA INSTITUTE OF TECHNOLOGY") || upper.contains("BITS")) {
            return "BITS";
        }
        if (upper.contains("INTERNATIONAL INSTITUTE OF INFORMATION TECHNOLOGY") || upper.contains("IIIT")) {
            return "IIIT";
        }

        if (institution.contains("(") && institution.contains(")")) {
            int start = institution.indexOf("(");
            int end = institution.indexOf(")");
            if (start < end) {
                String sub = institution.substring(start + 1, end).trim().toUpperCase();
                if (!sub.isBlank()) {
                    return sub;
                }
            }
        }

        String cleaned = institution.trim();
        if (cleaned.length() <= 10) {
            return cleaned.toUpperCase();
        }

        String[] words = cleaned.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            String wordUpper = w.toUpperCase().replaceAll("[^A-Z]", "");
            if (!wordUpper.isEmpty()) {
                if (!w.equalsIgnoreCase("of") && !w.equalsIgnoreCase("and") && !w.equalsIgnoreCase("in") && !w.equalsIgnoreCase("for") && !w.equalsIgnoreCase("the")) {
                    sb.append(wordUpper.charAt(0));
                }
            }
        }
        String abbrev = sb.toString();
        return abbrev.isEmpty() ? cleaned.toUpperCase() : abbrev;
    }

    private String generateReason(boolean degreeMatched, boolean fieldMatched, boolean hasPref, boolean instituteMatched) {
        if (!degreeMatched) {
            return "Required degree level is not met.";
        }
        if (!fieldMatched) {
            return "Degree satisfies the job requirements, but the field of study does not match.";
        }
        if (hasPref) {
            if (instituteMatched) {
                return "Degree and field satisfy the job requirements, and the candidate belongs to one of the preferred institute groups.";
            } else {
                return "Degree and field satisfy the job requirements, but the candidate does not belong to one of the preferred institute groups.";
            }
        }
        return "Degree and field satisfy the job requirements.";
    }
}
