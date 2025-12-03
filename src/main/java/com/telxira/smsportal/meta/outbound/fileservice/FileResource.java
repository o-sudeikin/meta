package com.telxira.smsportal.meta.outbound.fileservice;

import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Flux;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

import static com.telxira.smsportal.meta.outbound.fileservice.S3FileService.ORIGINAL_NAME;

public record FileResource(
        Map<String, String> metadata,
        Flux<ByteBuffer> buffer
) {

    public String contentType() {
        return metadata.get(HttpHeaders.CONTENT_TYPE);
    }

    public Long contentLength() {
        return Long.parseLong(metadata.get(HttpHeaders.CONTENT_LENGTH));
    }

    public String contentDisposition() {
        return metadata.get(HttpHeaders.CONTENT_DISPOSITION);
    }

    public static class MetadataBuilder {
        private final Map<String, String> metadata = new HashMap<>();

        public MetadataBuilder withFilename(String value) {
            metadata.put("filename", value);
            return this;
        }

        public MetadataBuilder withOriginalName(String value) {
            metadata.put(ORIGINAL_NAME, value);
            return this;
        }

        public MetadataBuilder withContentType(String value) {
            metadata.put(HttpHeaders.CONTENT_TYPE, value);
            return this;
        }

        public MetadataBuilder withContentLength(Long value) {
            metadata.put(HttpHeaders.CONTENT_LENGTH, value.toString());
            return this;
        }

        public MetadataBuilder withContentDisposition(String value) {
            metadata.put(HttpHeaders.CONTENT_DISPOSITION, value);
            return this;
        }

        public Map<String, String> build() {
            return metadata;
        }
    }

}
