package com.telxira.smsportal.meta.core.cache;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FileMetadataCacheService {

    private final Map<String, Map<String, String>> metadataCache = new ConcurrentHashMap<>();

    public void addMetadata(String url, Map<String, String> fileMetadata) {
        metadataCache.put(url, fileMetadata);
    }

    public Map<String, String> getMetadata(String url) {
        return metadataCache.get(url);
    }
}
