package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.MetaFeignExceptionHandler;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessProfileData;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessProfileRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessProfileUpdateRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessUpdateProfileResponse;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.*;
import com.telxira.smsportal.meta.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactivefeign.publisher.retry.OutOfRetriesException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

import static com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageResponse.errorResponse;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

@Slf4j
@RequiredArgsConstructor
public class WhatsAppClient {

    private final WhatsAppRestClient restClient;
    private final MetaFeignExceptionHandler feignExceptionHandler;
    private final WhatsAppMediaClient mediaClient;
    private final FileUploadClient fileUploadClient;

    public Mono<? extends MessageResponse> sendMessage(WhatsAppMessageRequest request) {
        MessageRequest whatsAppRequest = request.message();
        String whatsAppRequestJsonPayload = JsonUtil.toJson(whatsAppRequest);
        log.info("Sending WhatsApp message {}", whatsAppRequestJsonPayload);
        return restClient.sendMessage(
                        request.authorization(),
                        request.fromPhoneNumberId(),
                        whatsAppRequest
                )
                .map(response -> WhatsAppMessageResponse.builder()
                        .messagingProduct(response.messagingProduct())
                        .contacts(rewriteContacts(response.contacts()))
                        .messages(rewriteMessages(response.messages()))
                        .success(response.success())
                        .build())
                .onErrorResume(OutOfRetriesException.class, e -> Mono.just(errorResponse(feignExceptionHandler.extractError(e))));
    }

    public Mono<WhatsAppMedia> downloadMedia(WhatsAppMediaInfoRequest request) {
        return restClient.getMediaInfo(
                request.authorization(),
                request.fromPhoneNumberId(),
                request.mediaId()
        ).map(info -> {
            log.info("Downloading media from URL: {}", info.url());
            return mediaClient.downloadFile(
                    WhatsAppMediaRequest.builder()
                            .accessToken(request.accessToken())
                            .url(info.url())
                            .build()
            ).as(buffer -> WhatsAppMedia.builder()
                    .info(info)
                    .buffer(buffer)
                    .build()
            );
        });
    }

    public Mono<WhatsAppMediaFile.CreateSession.Response> createSession(WhatsAppMediaFile.CreateSession.Request request) {
        return Mono.fromCallable(
                // The wrap is a temporary solution for an error described here:
                // https://stackoverflow.com/questions/76343458/feign-reactor-core-reactiveretrypolicy-causing-a-huge-delay-in-the-api-response
                () -> restClient.createSession(
                                request.sessionCreationRequest().appId(),
                                request.sessionCreationRequest().fileLength(),
                                request.sessionCreationRequest().fileType(),
                                request.accessToken()
                        )
                        .map(WhatsAppMediaFile.CreateSession.Response::id)
                        .map(WhatsAppMediaFile.CreateSession.Response::new).block()
        ).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<WhatsAppMediaFile.UploadFile.Response> uploadFile(WhatsAppMediaFile.UploadFile.Request request) {
        return fileUploadClient.uploadFile(request);
    }

    private static List<WhatsAppMessageResponse.Contact> rewriteContacts(List<SendMessageResponse.Contact> contacts) {
        return emptyIfNull(contacts).stream().map(WhatsAppClient::rewriteContact).collect(toList());
    }

    private static WhatsAppMessageResponse.Contact rewriteContact(SendMessageResponse.Contact contact) {
        return WhatsAppMessageResponse.Contact.builder()
                .input(contact.input())
                .waId(contact.waId())
                .build();
    }

    private static List<WhatsAppMessageResponse.Message> rewriteMessages(List<SendMessageResponse.Message> messages) {
        return emptyIfNull(messages).stream().map(WhatsAppClient::rewriteMessage).collect(toList());
    }

    private static WhatsAppMessageResponse.Message rewriteMessage(SendMessageResponse.Message message) {
        return WhatsAppMessageResponse.Message.builder()
                .id(message.id())
                .build();
    }

    public Mono<MessengerBusinessProfileData> getPageDetails(MessengerBusinessProfileRequest businessProfileRequest) {
        return Mono.fromCallable(
                // The wrap is a temporary solution for an error described here:
                // https://stackoverflow.com/questions/76343458/feign-reactor-core-reactiveretrypolicy-causing-a-huge-delay-in-the-api-response
                () -> restClient.getPageDetails(
                        businessProfileRequest.pageId(),
                        businessProfileRequest.authorization(),
                        "about,attire,bio,location,hours,emails,website").block()
        ).subscribeOn(Schedulers.boundedElastic());

    }

    public Mono<MessengerBusinessUpdateProfileResponse> updatePageDetails(
            MessengerBusinessProfileUpdateRequest messengerBusinessProfileUpdateRequest) {
        return Mono.fromCallable(
                // The wrap is a temporary solution for an error described here:
                // https://stackoverflow.com/questions/76343458/feign-reactor-core-reactiveretrypolicy-causing-a-huge-delay-in-the-api-response
                () -> restClient.updatePageDetails(
                        messengerBusinessProfileUpdateRequest.pageId(),
                        messengerBusinessProfileUpdateRequest.authorization(),
                        messengerBusinessProfileUpdateRequest.messengerBusinessProfileData()).block()
        ).subscribeOn(Schedulers.boundedElastic());
    }
}
