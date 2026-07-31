package com.Resume.ResumeAnalyzerApp.resume.entity;

import com.Resume.ResumeAnalyzerApp.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    private String phone;

    @Column(length = 4000)
    private String summary;

    @Column(length = 4000)
    private String achievements;

    @Column(length = 4000)
    private String extracurriculars;

    private String originalFileName;

    private String storedFileName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeSkill> skills = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeProject> projects = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeExperience> experiences = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeEducation> education = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeCertification> certifications = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeLink> links = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeAchievement> achievementsList = new ArrayList<>();

    public void addSkill(ResumeSkill skill) {
        if (skill == null || skill.getName() == null || skill.getName().isBlank()) {
            return;
        }
        boolean exists = skills.stream()
                .anyMatch(s -> s.getName() != null && s.getName().equalsIgnoreCase(skill.getName().trim()));
        if (!exists) {
            skills.add(skill);
            skill.setResume(this);
        }
    }

    public void addProject(ResumeProject project) {
        projects.add(project);
        project.setResume(this);
    }

    public void addExperience(ResumeExperience experience) {
        experiences.add(experience);
        experience.setResume(this);
    }

    public void addEducation(ResumeEducation educationEntry) {
        education.add(educationEntry);
        educationEntry.setResume(this);
    }

    public void addCertification(ResumeCertification certification) {
        certifications.add(certification);
        certification.setResume(this);
    }

    public void addLink(ResumeLink link) {
        links.add(link);
        link.setResume(this);
    }

    public void addAchievement(ResumeAchievement achievement) {
        achievementsList.add(achievement);
        achievement.setResume(this);
    }

    public void clearParsedData() {
        skills.clear();
        projects.clear();
        experiences.clear();
        education.clear();
        certifications.clear();
        links.clear();
        achievementsList.clear();
    }
}
