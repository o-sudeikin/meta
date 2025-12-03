package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.vo.InvoiceFileData;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.List;

public abstract class InvoiceFileDataBuilder {
    public abstract Mono<InvoiceFileData> buildInvoiceFileData(String invoiceId, List<String> fileUrls);

    protected abstract Mono<byte[]> downloadFile(String invoiceId);

    protected String extractFilename(String fileUrl) {
        return fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
    }


    private Mono<byte[]> fluxToByteArray(Flux<ByteBuffer> flux) {
        return flux.collectList()
                .map(buffers -> {
                    int totalSize = buffers.stream().mapToInt(ByteBuffer::remaining).sum();
                    ByteBuffer resultBuffer = ByteBuffer.allocate(totalSize);
                    buffers.forEach(resultBuffer::put);
                    return resultBuffer.array();
                });
    }

    protected Mono<byte[]> extractFileContent(ResponseEntity<Flux<ByteBuffer>> responseEntity) {
        if (responseEntity.getStatusCode().isError() || responseEntity.getBody() == null) {
            throw new RuntimeException("Failed to download file");
        }

        Flux<ByteBuffer> body = responseEntity.getBody();
        return fluxToByteArray(body);
    }

    protected static String getFileUrl(List<String> fileUrls, String fileFormatSuffix) {
        return fileUrls.stream()
                .filter(s -> s.endsWith(fileFormatSuffix))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("No invoice file found for format: " + fileFormatSuffix));
    }
}
