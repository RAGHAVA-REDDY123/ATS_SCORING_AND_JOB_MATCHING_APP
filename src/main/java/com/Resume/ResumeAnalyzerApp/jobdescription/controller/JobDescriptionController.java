package com.Resume.ResumeAnalyzerApp.jobdescription.controller;

import com.Resume.ResumeAnalyzerApp.jobdescription.entity.JobDescription;
import com.Resume.ResumeAnalyzerApp.jobdescription.service.JobDescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/jd")
@RequiredArgsConstructor
public class JobDescriptionController {

    private final JobDescriptionService jobDescriptionService;

    @PostMapping(value = "/parse", consumes = org.springframework.http.MediaType.ALL_VALUE)
    public ResponseEntity<JobDescription> parseJobDescription(jakarta.servlet.http.HttpServletRequest request) throws IOException {
        String body = new String(request.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        String textToParse = extractJdText(body);
        JobDescription jd = jobDescriptionService.parseAndSave(textToParse);
        return ResponseEntity.ok(jd);
    }

    private String extractJdText(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        String trimmed = body.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() > 1) {
            try {
                return new com.fasterxml.jackson.databind.ObjectMapper().readValue(trimmed, String.class);
            } catch (Exception ignored) {
                trimmed = trimmed.substring(1, trimmed.length() - 1);
            }
        }
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            try {
                com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(trimmed);
                if (node.has("jdText")) {
                    return node.get("jdText").asText();
                }
            } catch (Exception ignored) {
            }
        }
        return trimmed;
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDescription> getJobDescription(@PathVariable Long id) {
        JobDescription jd = jobDescriptionService.getById(id);
        return ResponseEntity.ok(jd);
    }

    @GetMapping
    public ResponseEntity<List<JobDescription>> getAllJobDescriptions() {
        return ResponseEntity.ok(jobDescriptionService.getAll());
    }
}
