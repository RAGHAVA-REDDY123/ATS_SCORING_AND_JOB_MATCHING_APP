package com.Resume.ResumeAnalyzerApp.storage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LocalStorageService implements StorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String upload(MultipartFile file, String fileName) {

        validatePdf(file);

        try {
            Path uploadPath = Paths.get(uploadDir);

            Files.createDirectories(uploadPath);

            Path destination = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);

            return fileName;

        } catch (IOException e) {
            throw new RuntimeException("Unable to upload file.", e);
        }
    }

    @Override
    public Resource download(String fileName) {

        try {
            Path file = Paths.get(uploadDir).resolve(fileName);

            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new RuntimeException("File not found.");

        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid file path.", e);
        }
    }

    @Override
    public void delete(String fileName) {

        try {
            Path file = Paths.get(uploadDir).resolve(fileName);

            Files.deleteIfExists(file);

        } catch (IOException e) {
            throw new RuntimeException("Unable to delete file.", e);
        }
    }

    private void validatePdf(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please upload a PDF file.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("File size must not exceed 5 MB.");
        }

        String contentType = file.getContentType();

        if (!Objects.equals(contentType, "application/pdf")) {
            throw new RuntimeException("Only PDF files are allowed.");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed.");
        }

        try {
            byte[] header = new byte[5];

            if (file.getInputStream().read(header) != 5 ||
                    !"%PDF-".equals(new String(header))) {
                throw new RuntimeException("Invalid PDF file.");
            }

        } catch (IOException e) {
            throw new RuntimeException("Unable to validate PDF.", e);
        }
    }
}