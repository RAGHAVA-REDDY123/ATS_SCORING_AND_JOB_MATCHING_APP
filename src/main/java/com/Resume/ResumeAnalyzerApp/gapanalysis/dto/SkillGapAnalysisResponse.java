package com.Resume.ResumeAnalyzerApp.gapanalysis.dto;

import com.Resume.ResumeAnalyzerApp.matching.dto.MatchLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillGapAnalysisResponse {
    private Long resumeId;
    private Long jobId;

    private int atsScore;
    private MatchLevel matchLevel;

    private GapSummary summary;

    private List<GapDetail> topPriorities;

    private List<GapDetail> skillGaps;
    private List<GapDetail> projectEvidenceGaps;
    private List<GapDetail> experienceGaps;
    private List<GapDetail> educationGaps;
    private List<GapDetail> certificationGaps;
    private List<GapDetail> softSkillGaps;
}
