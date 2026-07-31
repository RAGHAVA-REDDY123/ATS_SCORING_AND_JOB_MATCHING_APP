package com.Resume.ResumeAnalyzerApp.resume.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.Resume.ResumeAnalyzerApp.parser.model.ParsedResume;
import com.Resume.ResumeAnalyzerApp.resume.dto.ResumeResponse;
import com.Resume.ResumeAnalyzerApp.resume.service.ResumeProcessingService;
import com.Resume.ResumeAnalyzerApp.user.entity.User;


@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeProcessingService processingService;

    @PostMapping("/upload")
    public ResponseEntity<ResumeResponse> uploadResume(
            @RequestParam MultipartFile file,
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                processingService.uploadResume(file, user));
    }

    @PostMapping("/{resumeId}/parse")
    public ResponseEntity<ParsedResume> parseResume(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                processingService.parseResume(resumeId, user));
    }

    @GetMapping("/current")
    public ResponseEntity<ResumeResponse> getResume(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                processingService.getResume(user));
    }

    @DeleteMapping
    public ResponseEntity<String> deleteResume(
            @AuthenticationPrincipal User user) {

        processingService.deleteResume(user);

        return ResponseEntity.ok("Resume deleted successfully.");
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadResume(
            @AuthenticationPrincipal User user) {

        Resource resource =
                processingService.downloadResume(user);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}