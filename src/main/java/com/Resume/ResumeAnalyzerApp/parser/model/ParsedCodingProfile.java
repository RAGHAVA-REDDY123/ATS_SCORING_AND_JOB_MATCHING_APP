package com.Resume.ResumeAnalyzerApp.parser.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParsedCodingProfile
{
    private String platform;
    private String username;
    private String profileUrl;
    private String rating;
    private String maxRating;
    private String rank;
    private String solvedProblems;
}