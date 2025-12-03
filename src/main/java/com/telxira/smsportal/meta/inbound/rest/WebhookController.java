package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.ChannelType;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.Codes.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Slf4j
@RequestMapping("/api/{channel}/webhooks")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Hidden
class WebhookController {

    private final WebhookVerifier webhookVerifier;
    private final WebhookPayloadHandler payloadHandler;

    @GetMapping
    public Mono<Integer> verifyWebhook(
            @Parameter(schema = @Schema(type = "string", allowableValues = {WHATSAPP_CODE, MESSENGER_CODE, INSTAGRAM_CODE}))
            @PathVariable ChannelType channel,
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.challenge") int challenge,
            @RequestParam("hub.verify_token") String verifyToken) {
        if (webhookVerifier.isValid(mode, verifyToken)) {
            log.info("Webhook verified successfully.");
            return Mono.just(challenge);
        } else {
            return Mono.error(new WebhookVerificationException("Cannot verify token in given mode"));
        }
    }

    @SneakyThrows
    @PostMapping
    public void handleEvent(
            @Parameter(schema = @Schema(type = "string", allowableValues = {WHATSAPP_CODE, MESSENGER_CODE, INSTAGRAM_CODE}))
            @PathVariable ChannelType channel,
            @RequestBody String payload
    ) {
        log.info("Incoming message has come - channel: {}, payload: {}", channel, payload);
        payloadHandler.handle(payload);
    }

    @ResponseStatus(BAD_REQUEST)
    private static class WebhookVerificationException extends RuntimeException {
        public WebhookVerificationException(String message) {
            super(message);
        }
    }
}
