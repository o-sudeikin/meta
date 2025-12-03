package com.telxira.smsportal.meta.outbound.meta.messenger;

import com.telxira.smsportal.meta.outbound.meta.MetaFeignExceptionHandler;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerMessageResponse;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import lombok.RequiredArgsConstructor;
import reactivefeign.publisher.retry.OutOfRetriesException;
import reactor.core.publisher.Mono;

import static com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerMessageResponse.errorResponse;


@RequiredArgsConstructor
public class MessengerClient {

    private final MessengerRestClient restClient;
    private final MetaFeignExceptionHandler feignExceptionHandler;

    public Mono<? extends MessageResponse> sendMessage(MessengerMessageRequest request) {
        return restClient.sendMessage(
                        request.senderId(),
                        request.authorization(),
                        request.accessToken(),
                        request.message()
                )
                .map(response -> SendMessengerMessageResponse.builder()
                        .messageId(response.messageId())
                        .recipientId(response.recipientId())
                        .success(true)
                        .build())
                .onErrorResume(OutOfRetriesException.class, e -> Mono.just(errorResponse(feignExceptionHandler.extractError(e))));
    }
}
