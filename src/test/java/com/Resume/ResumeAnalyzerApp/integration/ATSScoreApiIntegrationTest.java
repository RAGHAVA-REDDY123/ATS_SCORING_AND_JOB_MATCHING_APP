package com.Resume.ResumeAnalyzerApp.integration;

import com.Resume.ResumeAnalyzerApp.cache.ATSCacheService;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobRequiredSkill;
import com.Resume.ResumeAnalyzerApp.jobdescription.repository.JobDescriptionRepository;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeExperience;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ATSScoreApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    private Long savedResumeId;
    private Long savedJobDescriptionId;

    @BeforeEach
    void setUp() {
        // Clear ATS cache to prevent cross-test cache pollution
        Cache cache = cacheManager.getCache(ATSCacheService.CACHE_NAME);
        if (cache != null) {
            cache.clear();
        }

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        // 1. Create candidate Resume with Java, Spring Boot skills, and 4 years experience
        Resume resume = Resume.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .summary("Experienced Backend Engineer")
                .build();

        ResumeSkill s1 = new ResumeSkill();
        s1.setName("Java");
        resume.addSkill(s1);

        ResumeSkill s2 = new ResumeSkill();
        s2.setName("Spring Boot");
        resume.addSkill(s2);

        ResumeExperience exp = new ResumeExperience();
        exp.setYearsOfExperience(4.0);
        resume.addExperience(exp);

        Resume savedResume = resumeRepository.saveAndFlush(resume);
        savedResumeId = savedResume.getId();

        // 2. Create JobDescription requiring 3 years experience and skills Java & Docker
        JobDescription jd = JobDescription.builder()
                .jobTitle("Senior Java Developer")
                .company("Tech Corp")
                .requiredExperience("5 years")
                .build();

        JobRequiredSkill req1 = new JobRequiredSkill();
        req1.setName("Java");
        jd.addRequiredSkill(req1);

        JobRequiredSkill req2 = new JobRequiredSkill();
        req2.setName("Docker");
        jd.addRequiredSkill(req2);

        JobDescription savedJd = jobDescriptionRepository.saveAndFlush(jd);
        savedJobDescriptionId = savedJd.getId();
    }

    @Test
    @WithMockUser
    @DisplayName("1. ATS Score API Integration Test: Should calculate ATS score and return detailed breakdown via API endpoint")
    void shouldCalculateATSScoreViaApiEndpoint() throws Exception {
        String jsonPayload = String.format("{\"resumeId\": %d, \"jobDescriptionId\": %d}", savedResumeId, savedJobDescriptionId);

        mockMvc.perform(post("/api/matching/score")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atsScore", is(notNullValue())))
                .andExpect(jsonPath("$.matchLevel", is(notNullValue())))
                .andExpect(jsonPath("$.eligibility.eligible", is(false)))
                .andExpect(jsonPath("$.breakdown.skills", is(notNullValue())))
                .andExpect(jsonPath("$.breakdown.skills.matchedRequired", hasItem("Java")))
                .andExpect(jsonPath("$.breakdown.skills.missingRequired", hasItem("Docker")))
                .andExpect(jsonPath("$.gaps.critical", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.gaps.critical[0].name", is("Docker")));
    }
}
