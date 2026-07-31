package com.Resume.ResumeAnalyzerApp.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ATSGapResult {
    @Builder.Default
    private List<GapItem> critical = new ArrayList<>();

    @Builder.Default
    private List<GapItem> recommended = new ArrayList<>();
}
