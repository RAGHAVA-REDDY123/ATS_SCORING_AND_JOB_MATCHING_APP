package com.Resume.ResumeAnalyzerApp.jobdescription.service;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.mapper.JobDescriptionMapper;
import com.Resume.ResumeAnalyzerApp.jobdescription.model.ParsedJobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.repository.JobDescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobDescriptionServiceImpl implements JobDescriptionService {

    private final JobDescriptionParserService jdParserService;
    private final JobDescriptionMapper jdMapper;
    private final JobDescriptionRepository jdRepository;
    private final com.Resume.ResumeAnalyzerApp.cache.ATSCacheService atsCacheService;

    @Override
    @Transactional
    public JobDescription parseAndSave(String jdText) throws IOException {
        ParsedJobDescription parsed = jdParserService.parse(jdText);
        JobDescription entity = jdMapper.toEntity(parsed);
        JobDescription savedEntity = jdRepository.save(entity);
        atsCacheService.evictByJobId(savedEntity.getId());
        if (savedEntity.getJob() != null) {
            atsCacheService.evictByJobId(savedEntity.getJob().getId());
        }
        return savedEntity;
    }

    @Override
    @Transactional(readOnly = true)
    public JobDescription getById(Long id) {
        return jdRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job Description not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobDescription> getAll() {
        return jdRepository.findAll();
    }
}
