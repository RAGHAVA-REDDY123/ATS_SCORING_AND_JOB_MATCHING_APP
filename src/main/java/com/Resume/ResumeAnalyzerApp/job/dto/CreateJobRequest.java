package com.Resume.ResumeAnalyzerApp.job.dto;

import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotBlank(message = "Company must not be blank")
    private String company;

    private String location;

    @NotNull(message = "Job type must not be null")
    private JobType jobType;

    @NotBlank(message = "Description must not be blank")
    private String description;
}
