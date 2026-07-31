package com.Resume.ResumeAnalyzerApp.resume.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeResponse
{

    private Long id;

    private String originalFileName;
    
    private String message;

}