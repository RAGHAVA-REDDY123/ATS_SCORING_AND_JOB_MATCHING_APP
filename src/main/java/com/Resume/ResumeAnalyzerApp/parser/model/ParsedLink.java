package com.Resume.ResumeAnalyzerApp.parser.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedLink {
    @com.fasterxml.jackson.annotation.JsonAlias("platform")
    private String label;
    private String url;
}
