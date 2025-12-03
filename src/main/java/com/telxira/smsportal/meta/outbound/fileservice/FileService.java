package com.telxira.smsportal.meta.outbound.fileservice;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.Map;

public interface FileService {

    Mono<String> uploadFile(Flux<ByteBuffer> file, String mimeType, String filename);

    Mono<Boolean> deleteFile(String filename);

    Mono<FileResource> downloadFile(String objectKey);

    Mono<Map<String, String>> getFileMetadata(String objectKey);
}
