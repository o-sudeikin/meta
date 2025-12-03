package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageAnalyticsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@ReactiveFeignClient(
        name = "whatsappAnalytics",
        url = "${whatsapp.api.url}",
        configuration = WhatsAppAnalyticsRestClientConfig.class)
interface WhatsAppAnalyticsRestClient {

    @GetMapping(
            path = "/{businessAccountId}", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
    Mono<WhatsAppConversationAnalyticsResponse> getConversationAnalytics(
            @PathVariable String businessAccountId,
            @RequestParam("access_token") String accessToken,
            @RequestParam String fields);

    @GetMapping(
            path = "/{businessAccountId}", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
    Mono<WhatsAppMessagingAnalyticsResponse> getMessagingAnalytics(
            @PathVariable String businessAccountId,
            @RequestParam("access_token") String accessToken,
            @RequestParam String fields);

    @GetMapping(
            path = "/{businessAccountId}", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
    Mono<WhatsAppMessageAnalyticsResponse> getPricingAnalytics(
            @PathVariable String businessAccountId,
            @RequestParam("access_token") String accessToken,
            @RequestParam String fields);
}
