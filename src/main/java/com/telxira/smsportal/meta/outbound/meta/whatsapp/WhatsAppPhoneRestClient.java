package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppPhoneNumberResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ReactiveFeignClient(
        name = "whatsappPhoneNumber",
        url = "${whatsapp.api.url}",
        configuration = WhatsAppAnalyticsRestClientConfig.class)
interface WhatsAppPhoneRestClient {

    @GetMapping(
            path = "/{businessAccountId}/phone_numbers",
            produces = APPLICATION_JSON_VALUE,
            consumes = APPLICATION_JSON_VALUE)
    Mono<WhatsAppPhoneNumberResponse> getPhoneNumbers(
            @PathVariable("businessAccountId") String businessAccountId,
            @RequestParam("access_token") String accessToken,
            @RequestParam("fields") String fields);

}
