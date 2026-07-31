package com.Resume.ResumeAnalyzerApp.integration;

import com.Resume.ResumeAnalyzerApp.job.entity.Job;
import com.Resume.ResumeAnalyzerApp.job.entity.JobStatus;
import com.Resume.ResumeAnalyzerApp.job.entity.JobType;
import com.Resume.ResumeAnalyzerApp.job.repository.JobRepository;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobRequiredSkill;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import com.Resume.ResumeAnalyzerApp.user.entity.User;
import com.Resume.ResumeAnalyzerApp.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class JobRecommendationIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobRepository jobRepository;

    private User testUser;
    private Long savedResumeId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        // 1. Create User
        testUser = userRepository.saveAndFlush(User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.rec@example.com")
                .password("password123")
                .build());

        // 2. Create Candidate Resume owned by User with skills and 3 years experience
        Resume resume = Resume.builder()
                .name("John Doe")
                .email("john.rec@example.com")
                .user(testUser)
                .build();

        ResumeSkill s1 = new ResumeSkill();
        s1.setName("Java");
        resume.addSkill(s1);

        ResumeSkill s2 = new ResumeSkill();
        s2.setName("Spring Boot");
        resume.addSkill(s2);

        ResumeExperience exp = new ResumeExperience();
        exp.setYearsOfExperience(3.0);
        resume.addExperience(exp);

        Resume savedResume = resumeRepository.saveAndFlush(resume);
        savedResumeId = savedResume.getId();

        // 3. Create Job 1 (High Match - Java & Spring Boot)
        Job job1 = Job.builder()
                .title("Senior Java Lead")
                .company("Acme Corp")
                .location("Remote")
                .jobType(JobType.FULL_TIME)
                .status(JobStatus.ACTIVE)
                .build();
        JobDescription jd1 = JobDescription.builder()
                .jobTitle("Senior Java Lead")
                .company("Acme Corp")
                .requiredExperience("2 years")
                .job(job1)
                .build();
        JobRequiredSkill r1 = new JobRequiredSkill();
        r1.setName("Java");
        jd1.addRequiredSkill(r1);
        JobRequiredSkill r2 = new JobRequiredSkill();
        r2.setName("Spring Boot");
        jd1.addRequiredSkill(r2);
        job1.setJobDescription(jd1);
        jobRepository.saveAndFlush(job1);

        // 4. Create Job 2 (Medium Match - Java & Docker)
        Job job2 = Job.builder()
                .title("Backend Engineer")
                .company("Beta Tech")
                .location("Remote")
                .jobType(JobType.FULL_TIME)
                .status(JobStatus.ACTIVE)
                .build();
        JobDescription jd2 = JobDescription.builder()
                .jobTitle("Backend Engineer")
                .company("Beta Tech")
                .requiredExperience("2 years")
                .job(job2)
                .build();
        JobRequiredSkill r3 = new JobRequiredSkill();
        r3.setName("Java");
        jd2.addRequiredSkill(r3);
        JobRequiredSkill r4 = new JobRequiredSkill();
        r4.setName("Docker");
        jd2.addRequiredSkill(r4);
        job2.setJobDescription(jd2);
        jobRepository.saveAndFlush(job2);

        // 5. Create Job 3 (Low Match - Python)
        Job job3 = Job.builder()
                .title("Python Developer")
                .company("Data Systems")
                .location("Remote")
                .jobType(JobType.FULL_TIME)
                .status(JobStatus.ACTIVE)
                .build();
        JobDescription jd3 = JobDescription.builder()
                .jobTitle("Python Developer")
                .company("Data Systems")
                .requiredExperience("2 years")
                .job(job3)
                .build();
        JobRequiredSkill r5 = new JobRequiredSkill();
        r5.setName("Python");
        jd3.addRequiredSkill(r5);
        job3.setJobDescription(jd3);
        jobRepository.saveAndFlush(job3);
    }

    @Test
    @DisplayName("3. Job Recommendation Integration Test: Should return filtered, ranked job recommendations with limit respected")
    void shouldReturnRankedJobRecommendationsForResume() throws Exception {
        mockMvc.perform(get("/api/recommendations/resumes/" + savedResumeId)
                        .param("limit", "2")
                        .with(user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Senior Java Lead")))
                .andExpect(jsonPath("$[0].company", is("Acme Corp")))
                .andExpect(jsonPath("$[0].match.atsScore", is(greaterThan(0))))
                .andExpect(jsonPath("$[1].title", is("Backend Engineer")))
                .andExpect(jsonPath("$[0].match.atsScore", greaterThanOrEqualTo(100)));
    }
}
