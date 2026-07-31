package com.Resume.ResumeAnalyzerApp.normalization.config;

import com.Resume.ResumeAnalyzerApp.normalization.common.TextPreprocessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AliasLoader {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    private final Map<String, Map<String, String>> aliasMaps = new HashMap<>();

    @PostConstruct
    public void loadAliases() {
        loadMap("section-headers", "classpath:aliases/section-headers.json");
        loadMap("skills", "classpath:aliases/skills.json");
        loadMap("education", "classpath:aliases/education.json");
        loadMap("degrees", "classpath:aliases/degrees.json");
        loadMap("certifications", "classpath:aliases/certifications.json");
        loadMap("technologies", "classpath:aliases/technologies.json");
    }

    private void loadMap(String key, String path) {
        try {
            Resource resource = resourceLoader.getResource(path);
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream()) {
                    Object parsed = objectMapper.readValue(is, Object.class);
                    Map<String, String> lookupMap = new HashMap<>();

                    if (parsed instanceof Map<?, ?> map) {
                        for (Map.Entry<?, ?> entry : map.entrySet()) {
                            if (entry.getKey() == null) continue;
                            String canonical = entry.getKey().toString().trim();
                            Object value = entry.getValue();

                            if (value instanceof List<?> list) {
                                // Format: "Canonical": ["alias1", "alias2"]
                                for (Object aliasObj : list) {
                                    if (aliasObj != null) {
                                        String cleanAlias = TextPreprocessor.preprocess(aliasObj.toString());
                                        if (!cleanAlias.isBlank()) {
                                            lookupMap.put(cleanAlias, canonical);
                                        }
                                    }
                                }
                                // Also map preprocessed canonical to itself
                                String cleanCanonical = TextPreprocessor.preprocess(canonical);
                                if (!cleanCanonical.isBlank()) {
                                    lookupMap.put(cleanCanonical, canonical);
                                }
                            } else if (value instanceof String strVal) {
                                // Format: "alias": "Canonical"
                                String cleanAlias = TextPreprocessor.preprocess(entry.getKey().toString());
                                String cleanCanonicalValue = strVal.trim();
                                if (!cleanAlias.isBlank()) {
                                    lookupMap.put(cleanAlias, cleanCanonicalValue);
                                }
                            }
                        }
                    }

                    aliasMaps.put(key, Collections.unmodifiableMap(lookupMap));
                    log.info("Successfully loaded {} preprocessed alias entries for '{}' from {}", lookupMap.size(), key, path);
                }
            } else {
                log.warn("Alias configuration file not found at: {}", path);
                aliasMaps.put(key, Collections.emptyMap());
            }
        } catch (Exception e) {
            log.error("Failed to load alias map for " + key + " from " + path, e);
            aliasMaps.put(key, Collections.emptyMap());
        }
    }

    public Map<String, String> getAliasMap(String key) {
        return aliasMaps.getOrDefault(key, Collections.emptyMap());
    }
}
