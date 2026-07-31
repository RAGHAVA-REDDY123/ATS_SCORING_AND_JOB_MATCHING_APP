package com.Resume.ResumeAnalyzerApp.resume.service;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.parser.service.ResumeParserService;
import com.Resume.ResumeAnalyzerApp.resume.dto.ResumeResponse;
import com.Resume.ResumeAnalyzerApp.resume.entity.Resume;
import com.Resume.ResumeAnalyzerApp.resume.repository.ResumeRepository;
import com.Resume.ResumeAnalyzerApp.storage.service.StorageService;
import com.Resume.ResumeAnalyzerApp.user.entity.User;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Service
@RequiredArgsConstructor
public class ResumeProcessingServiceImpl
        implements ResumeProcessingService
{

    private final StorageService storageService;

    private final ResumeRepository resumeRepository;

    private final ResumeParserService resumeParserService;

    private final ResumePersistenceService resumePersistenceService;

    private final com.Resume.ResumeAnalyzerApp.cache.ATSCacheService atsCacheService;

    @Override
    @Transactional
    public ResumeResponse uploadResume(
            MultipartFile file,
            User user)
    {

        resumeRepository.findFirstByUser(user).ifPresent(existingResume -> {
            storageService.delete(existingResume.getStoredFileName());
            atsCacheService.evictByResumeId(existingResume.getId());
            resumeRepository.deleteById(existingResume.getId());
        });

        String fileName =
                "resume_" +
                        user.getId() +
                        "_" +
                        System.currentTimeMillis() +
                        ".pdf";

        storageService.upload(file, fileName);

        Resume resume = Resume.builder()
                .user(user)
                .originalFileName(file.getOriginalFilename())
                .storedFileName(fileName)
                .build();

        resume = resumeRepository.save(resume);

        return ResumeResponse.builder()
                .id(resume.getId())
                .originalFileName(resume.getOriginalFileName())
                .message("Resume uploaded successfully.")
                .build();

    }


    @Override
    @Transactional
    public ParsedResume parseResume(Long resumeId, User user) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found."));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Resume not found.");
        }

        if (resume.getStoredFileName() == null || resume.getStoredFileName().isBlank()) {
            throw new RuntimeException("Resume file not found.");
        }

        File tempFile = null;
        try {
            Resource resource = storageService.download(resume.getStoredFileName());
            tempFile = File.createTempFile("resume-", ".pdf");

            try (InputStream inputStream = resource.getInputStream()) {
                Files.copy(inputStream, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            ParsedResume parsedResume = resumeParserService.parse(tempFile);
            resumePersistenceService.saveParsedResume(resume.getId(), parsedResume);
            atsCacheService.evictByResumeId(resumeId);
            return parsedResume;
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse resume", e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    @Override
    public ResumeResponse getResume(User user) {

        Resume resume = resumeRepository.findFirstByUser(user)
                .orElseThrow(() -> new RuntimeException("Resume not found."));

        return ResumeResponse.builder()
                .id(resume.getId())
                .originalFileName(resume.getOriginalFileName())
                .message("Success")
                .build();
    }

    @Override
    public void deleteResume(User user) {

        Resume resume = resumeRepository.findFirstByUser(user)
                .orElseThrow(() -> new RuntimeException("Resume not found."));

        storageService.delete(resume.getStoredFileName());
        atsCacheService.evictByResumeId(resume.getId());

        resumeRepository.deleteById(resume.getId());
    }

    @Override
    public org.springframework.core.io.Resource downloadResume(User user) {

        Resume resume = resumeRepository.findFirstByUser(user)
                .orElseThrow(() -> new RuntimeException("Resume not found."));

        return (org.springframework.core.io.Resource) storageService.download(resume.getStoredFileName());
    }

}