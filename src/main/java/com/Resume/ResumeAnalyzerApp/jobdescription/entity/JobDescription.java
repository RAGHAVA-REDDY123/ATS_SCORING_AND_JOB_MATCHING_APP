package com.Resume.ResumeAnalyzerApp.jobdescription.entity;

import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_descriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = true, unique = true)
    private Job job;

    private String jobTitle;

    private String company;

    private String requiredExperience;

    private String requiredDegree;

    private String requiredField;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_preferred_institute_groups", joinColumns = @JoinColumn(name = "job_description_id"))
    @Column(name = "institute_group")
    @Builder.Default
    private List<String> preferredInstituteGroups = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobRequiredSkill> requiredSkills = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobPreferredSkill> preferredSkills = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobSoftSkill> softSkills = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobKeyword> keywords = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobTechnology> technologies = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobCertification> certifications = new ArrayList<>();

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JobResponsibility> responsibilities = new ArrayList<>();

    public void addRequiredSkill(JobRequiredSkill skill) {
        requiredSkills.add(skill);
        skill.setJobDescription(this);
    }

    public void addPreferredSkill(JobPreferredSkill skill) {
        preferredSkills.add(skill);
        skill.setJobDescription(this);
    }

    public void addSoftSkill(JobSoftSkill skill) {
        softSkills.add(skill);
        skill.setJobDescription(this);
    }

    public void addKeyword(JobKeyword keyword) {
        keywords.add(keyword);
        keyword.setJobDescription(this);
    }

    public void addTechnology(JobTechnology tech) {
        technologies.add(tech);
        tech.setJobDescription(this);
    }

    public void addCertification(JobCertification cert) {
        certifications.add(cert);
        cert.setJobDescription(this);
    }

    public void addResponsibility(JobResponsibility resp) {
        responsibilities.add(resp);
        resp.setJobDescription(this);
    }
}
