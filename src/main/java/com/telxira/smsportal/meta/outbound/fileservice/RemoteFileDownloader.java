package com.telxira.smsportal.meta.outbound.fileservice;

import reactor.core.publisher.Mono;

import java.net.URL;
import java.util.Map;

public interface RemoteFileDownloader {
    Mono<FileResource> downloadFile(String url);

    Mono<Map<String, String>> getFileMetadata(String url);

    Mono<Map<String, String>> getFileMetadata(URL address);
}
