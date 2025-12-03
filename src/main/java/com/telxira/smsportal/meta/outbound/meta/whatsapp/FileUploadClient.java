package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaFile;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


public class FileUploadClient {
    private final WebClient webClient;

    public FileUploadClient(String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    public Mono<WhatsAppMediaFile.UploadFile.Response> uploadFile(WhatsAppMediaFile.UploadFile.Request request) {

        return webClient
                .post()
                .uri("/" + request.uploadSessionId())
                .header("Authorization", "OAuth " + request.accessToken())
                .header("file_offset", "0")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .bodyValue(request.content())
                .retrieve()
                .bodyToMono(WhatsAppMediaFile.UploadFile.Response.class);
    }
}
