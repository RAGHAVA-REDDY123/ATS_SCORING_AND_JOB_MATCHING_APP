package com.Resume.ResumeAnalyzerApp.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse
{
    private Long userId;

    private String firstName;

    private String email;

    private String token;

    private String message;
}