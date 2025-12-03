package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.RetryableException;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import reactivefeign.ReactiveOptions;
import reactivefeign.client.ReactiveHttpResponse;
import reactivefeign.client.log.DefaultReactiveLogger;
import reactivefeign.client.log.ReactiveLoggerListener;
import reactivefeign.client.statushandler.ReactiveStatusHandler;
import reactivefeign.client.statushandler.ReactiveStatusHandlers;
import reactivefeign.retry.BasicReactiveRetryPolicy;
import reactivefeign.retry.ReactiveRetryPolicy;
import reactivefeign.webclient.WebClientFeignCustomizer;
import reactivefeign.webclient.WebReactiveOptions;

import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.function.BiFunction;

import static com.telxira.smsportal.JacksonConfig.META_OBJECT_MAPPER;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@Slf4j
public class WhatsAppRestClientConfig {

    private static final int TIMEOUT = 20_000;

    private final ObjectMapper metaObjectMapper;

    public WhatsAppRestClientConfig(
            @Qualifier(META_OBJECT_MAPPER) ObjectMapper metaObjectMapper) {
        this.metaObjectMapper = metaObjectMapper;
    }

    @Bean
    public ReactiveLoggerListener loggerListener() {
        return new DefaultReactiveLogger(Clock.systemUTC(), LoggerFactory.getLogger(WhatsAppRestClient.class));
    }

    @Bean
    public ReactiveRetryPolicy reactiveRetryPolicy(RetryConfig config) {
        return BasicReactiveRetryPolicy.retryWithBackoff(config.numOfRetries, config.retryIntervalMs);
    }

    @Bean
    public ReactiveStatusHandler reactiveStatusHandler() {
        return ReactiveStatusHandlers.throwOnStatus(
                (status) -> (status == 500), createError());
    }

    private BiFunction<String, ReactiveHttpResponse, Throwable> createError() {
        return (methodKey, response) -> new RetryableException(response.status(), "", null, Date.from(Instant.EPOCH),
                null);
    }

    @Bean
    public WebClientFeignCustomizer webClientFeignCustomizer() {
        return builder -> builder.exchangeStrategies(
                ExchangeStrategies
                        .builder()
                        .codecs(configurer -> {
                            configurer.registerDefaults(false);
                            configurer.customCodecs()
                                    .register(new Jackson2JsonEncoder(metaObjectMapper, APPLICATION_JSON));
                            configurer.customCodecs()
                                    .register(new Jackson2JsonDecoder(metaObjectMapper, APPLICATION_JSON));
                        }).build());
    }

    @Bean
    public ReactiveOptions reactiveOptions() {
        return new WebReactiveOptions.Builder()
                .setReadTimeoutMillis(TIMEOUT)
                .setWriteTimeoutMillis(TIMEOUT)
                .setResponseTimeoutMillis(TIMEOUT)
                .setConnectTimeoutMillis(TIMEOUT)
                .build();
    }

    @Bean
    public RequestInterceptor rqInterceptor() {
        return requestTemplate -> {
            String existingLocale = requestTemplate.queries().get("locale") != null ? requestTemplate.queries().get("locale").toString() : null;

            if (existingLocale == null) {
                log.info("Adding locale=en_US to request URL");
                requestTemplate.query("locale", "en_US");
            } else {
                log.info("Locale already exists in request: {}", existingLocale);
            }
        };
    }

    @Data
    @Accessors(fluent = true, chain = true)
    public static class RetryConfig {
        private int numOfRetries;
        private int retryIntervalMs;
    }
}
