package com.Resume.ResumeAnalyzerApp.integration;

import com.Resume.ResumeAnalyzerApp.cache.ATSCacheService;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobRequiredSkill;
import com.Resume.ResumeAnalyzerApp.jobdescription.repository.JobDescriptionRepository;
import com.Resume.ResumeAnalyzerApp.matching.dto.ATSScoreResult;
import com.Resume.ResumeAnalyzerApp.matching.service.JobMatchingService;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.entity.ResumeSkill;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import com.Resume.ResumeAnalyzerApp.scoring.ATSScoringService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ATSRedisCacheIntegrationTest {

    @Autowired
    private ATSScoringService atsScoringService;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    @MockitoSpyBean
    private JobMatchingService jobMatchingService;

    private Long resumeId;
    private Long jobDescriptionId;

    @BeforeEach
    void setUp() {
        // Clear ATS cache before test
        Cache cache = cacheManager.getCache(ATSCacheService.CACHE_NAME);
        if (cache != null) {
            cache.clear();
        }

        Resume resume = Resume.builder().name("Cache Tester").email("cache@example.com").build();
        ResumeSkill s1 = new ResumeSkill();
        s1.setName("Java");
        resume.addSkill(s1);
        Resume savedResume = resumeRepository.save(resume);
        resumeId = savedResume.getId();

        JobDescription jd = JobDescription.builder().jobTitle("Java Engineer").company("Cache Inc").build();
        JobRequiredSkill req = new JobRequiredSkill();
        req.setName("Java");
        jd.addRequiredSkill(req);
        JobDescription savedJd = jobDescriptionRepository.save(jd);
        jobDescriptionId = savedJd.getId();
    }

    @Test
    @DisplayName("2. Redis ATS Cache Integration Test: Should cache ATS score result on MISS and return cached result on HIT without re-running matching service")
    void shouldCacheATSScoreOnMissAndReturnFromCacheOnHit() {
        // 1. First Request - Cache MISS
        ATSScoreResult firstResult = atsScoringService.score(resumeId, jobDescriptionId);
        assertNotNull(firstResult);
        verify(jobMatchingService, times(1)).match(resumeId, jobDescriptionId);

        // Verify cache entry was actually created in CacheManager
        Cache cache = cacheManager.getCache(ATSCacheService.CACHE_NAME);
        assertNotNull(cache);
        String cacheKey = resumeId + ":" + jobDescriptionId;
        Cache.ValueWrapper valueWrapper = cache.get(cacheKey);
        assertNotNull(valueWrapper, "Cache entry must be present after first call");

        // 2. Second Identical Request - Cache HIT
        ATSScoreResult secondResult = atsScoringService.score(resumeId, jobDescriptionId);
        assertNotNull(secondResult);
        assertEquals(firstResult.getAtsScore(), secondResult.getAtsScore());

        // Verify jobMatchingService.match() was NOT called again (call count remains 1)
        verify(jobMatchingService, times(1)).match(resumeId, jobDescriptionId);
    }
}
