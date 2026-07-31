package com.Resume.ResumeAnalyzerApp.job.dto;

import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.job.entity.JobStatus;
import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private String title;
    private String company;
    private String location;
    private JobType jobType;
    private String rawDescription;
    private JobStatus status;
    private JobDescription jobDescription;

    public static JobResponse fromEntity(Job job) {
        if (job == null) return null;
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .rawDescription(job.getRawDescription())
                .status(job.getStatus())
                .jobDescription(job.getJobDescription())
                .build();
    }
}
