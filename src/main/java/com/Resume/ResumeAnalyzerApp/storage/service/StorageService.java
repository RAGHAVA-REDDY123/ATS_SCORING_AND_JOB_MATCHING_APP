package com.Resume.ResumeAnalyzerApp.storage.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String upload(MultipartFile file, String fileName);

    Resource download(String fileName);

    void delete(String fileName);
}