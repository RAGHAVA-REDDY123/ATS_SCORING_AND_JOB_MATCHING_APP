package com.Resume.ResumeAnalyzerApp.gapanalysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GapSummary {
    private int totalGaps;
    private int criticalGaps;
    private int highPriorityGaps;
    private int mediumPriorityGaps;
    private int lowPriorityGaps;
}
