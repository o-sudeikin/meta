package com.telxira.smsportal.meta.outbound.meta.messenger;

import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageResponse;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerAndInstagramMessageBody;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;


@ReactiveFeignClient(
        name = "messenger",
        url = "${whatsapp.api.url}",
        configuration = MessengerAndInstagramClientConfig.class
)
public interface MessengerRestClient {

    @PostMapping(
            path = "/{senderId}/messages",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MessengerMessageResponse> sendMessage(
            @PathVariable String senderId,
            @RequestHeader("Authorization") String authorization,
            @RequestParam("access_token") String accessToken,
            @RequestBody MessengerAndInstagramMessageBody request
    );
}
