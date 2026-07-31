package com.Resume.ResumeAnalyzerApp.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ATSCacheService {

    public static final String CACHE_NAME = "atsResults";
    private final RedisTemplate<String, Object> redisTemplate;

    public void evictByResumeId(Long resumeId) {
        if (resumeId == null) return;
        String pattern = CACHE_NAME + "::" + resumeId + ":*";
        scanAndDelete(pattern, "resumeId=" + resumeId);
    }

    public void evictByJobId(Long jobId) {
        if (jobId == null) return;
        String pattern = CACHE_NAME + "::*:" + jobId;
        scanAndDelete(pattern, "jobId=" + jobId);
    }

    private void scanAndDelete(String pattern, String context) {
        try {
            Set<String> keysToDelete = new HashSet<>();
            ScanOptions options = ScanOptions.scanOptions().match(pattern).count(100).build();

            try (Cursor<String> cursor = redisTemplate.scan(options)) {
                while (cursor.hasNext()) {
                    keysToDelete.add(cursor.next());
                }
            }

            if (!keysToDelete.isEmpty()) {
                redisTemplate.delete(keysToDelete);
                log.info("ATS cache invalidated [{}] - evicted {} entries", context, keysToDelete.size());
            } else {
                log.debug("ATS cache invalidation [{}] - no entries found", context);
            }
        } catch (Exception e) {
            log.warn("Failed to evict ATS cache entries for [{}] due to Redis error: {}", context, e.getMessage());
        }
    }
}
