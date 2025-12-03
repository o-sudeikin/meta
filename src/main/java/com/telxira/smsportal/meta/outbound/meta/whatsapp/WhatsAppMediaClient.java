package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.nio.ByteBuffer;
import java.time.Duration;

public class WhatsAppMediaClient {

    public static final int MEM_BUFFER_SIZE = 1024 * 1024 * 100;

    private final WebClient webClient;

    public WhatsAppMediaClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create(createCustomProvider())))
                .exchangeStrategies(
                        ExchangeStrategies.builder()
                                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(MEM_BUFFER_SIZE))
                                .build()
                )
                .build();
    }

    public Flux<ByteBuffer> downloadFile(WhatsAppMediaRequest request) {
        return webClient.get()
                .uri(request.url())
                .header(HttpHeaders.AUTHORIZATION, request.authorization())
                .retrieve()
                .bodyToFlux(ByteBuffer.class);
    }

    private ConnectionProvider createCustomProvider(){
        return ConnectionProvider.builder("custom")
                .maxConnections(500)
                .maxIdleTime(Duration.ofSeconds(20))
                .maxLifeTime(Duration.ofSeconds(60))
                .pendingAcquireTimeout(Duration.ofSeconds(60))
                .evictInBackground(Duration.ofSeconds(120)).build();
    }
}
