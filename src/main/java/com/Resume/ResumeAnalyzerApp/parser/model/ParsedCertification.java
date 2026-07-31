package com.Resume.ResumeAnalyzerApp.parser.model;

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
public class ParsedCertification {
    private String name;
    private String issuer;
    private String date;

    @Builder.Default
    private List<String> technologies = new ArrayList<>();
}
