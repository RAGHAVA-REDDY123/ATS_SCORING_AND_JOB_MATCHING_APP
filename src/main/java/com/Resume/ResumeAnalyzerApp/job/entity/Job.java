package com.Resume.ResumeAnalyzerApp.job.entity;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "jobs", indexes = {
    @Index(name = "idx_job_status_type", columnList = "status, jobType"),
    @Index(name = "idx_job_location", columnList = "location")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String company;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobType jobType;

    @Column(columnDefinition = "TEXT")
    private String rawDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private JobStatus status = JobStatus.ACTIVE;

    @OneToOne(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private JobDescription jobDescription;
}
