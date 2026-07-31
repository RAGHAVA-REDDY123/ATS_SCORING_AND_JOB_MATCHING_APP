package com.Resume.ResumeAnalyzerApp.gapanalysis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GapDetail {
    private String category;
    private String name;
    private GapPriority priority;
    private RequirementType requirementType;
    private GapStatus status;
    private String required;
    private String candidate;
    private String reason;
}
