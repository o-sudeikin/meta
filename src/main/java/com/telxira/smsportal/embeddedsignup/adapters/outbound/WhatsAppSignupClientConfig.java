package com.telxira.smsportal.embeddedsignup.adapters.outbound;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClient;
import feign.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactivefeign.ReactiveOptions;
import reactivefeign.client.log.DefaultReactiveLogger;
import reactivefeign.client.log.ReactiveLoggerListener;
import reactivefeign.retry.BasicReactiveRetryPolicy;
import reactivefeign.retry.ReactiveRetryPolicy;
import reactivefeign.webclient.WebReactiveOptions;
import java.time.Clock;

@Configuration
public class WhatsAppSignupClientConfig {

    private static final int TIMEOUT = 30_000;

    @Bean
    ReactiveOptions reactiveOptions() {
        return new WebReactiveOptions.Builder()
                .setReadTimeoutMillis(TIMEOUT)
                .setWriteTimeoutMillis(TIMEOUT)
                .setResponseTimeoutMillis(TIMEOUT)
                .build();
    }

    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    @Bean
    public ReactiveLoggerListener loggerListener() {
        return new DefaultReactiveLogger(Clock.systemUTC(), LoggerFactory.getLogger(WhatsAppRestClient.class));
    }

    @Bean
    ReactiveRetryPolicy retryPolicy() {
        return BasicReactiveRetryPolicy.retryWithBackoff(3, 3000);
    }
}
