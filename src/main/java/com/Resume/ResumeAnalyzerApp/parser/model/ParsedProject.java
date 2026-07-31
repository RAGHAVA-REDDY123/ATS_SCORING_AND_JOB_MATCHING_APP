package com.Resume.ResumeAnalyzerApp.parser.model;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedProject {
    private String name;
    private String description;

    @Builder.Default
    private List<String> technologies = new ArrayList<>();

    @Builder.Default
    private List<String> features = new ArrayList<>();

    @Builder.Default
    private List<String> keywords = new ArrayList<>();
}
