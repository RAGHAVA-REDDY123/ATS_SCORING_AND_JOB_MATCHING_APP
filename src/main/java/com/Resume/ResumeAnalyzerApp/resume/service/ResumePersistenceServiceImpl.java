package com.Resume.ResumeAnalyzerApp.resume.service;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.mapper.ResumeEntityMapper;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResumePersistenceServiceImpl implements ResumePersistenceService {

    private final ResumeRepository resumeRepository;
    private final ResumeEntityMapper resumeEntityMapper;

    @Override
    @Transactional
    public Resume saveParsedResume(Long resumeId, ParsedResume parsedResume) {
        Resume resumeEntity = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found."));

        resumeEntity.clearParsedData();
        resumeRepository.saveAndFlush(resumeEntity);

        resumeEntityMapper.updateResume(resumeEntity, parsedResume);
        return resumeRepository.save(resumeEntity);
    }
}
