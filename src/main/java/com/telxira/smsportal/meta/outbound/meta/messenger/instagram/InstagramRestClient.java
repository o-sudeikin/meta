package com.telxira.smsportal.meta.outbound.meta.messenger.instagram;

import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageResponse;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerAndInstagramMessageBody;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerAndInstagramClientConfig;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;


@ReactiveFeignClient(
        name = "instagram",
        url = "${whatsapp.api.url}",
        configuration = MessengerAndInstagramClientConfig.class
)
public interface InstagramRestClient {

    @PostMapping(
            path = "/me/messages",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MessengerMessageResponse> sendMessage(
            @RequestParam("access_token") String accessToken,
            @RequestBody MessengerAndInstagramMessageBody request
    );
}
