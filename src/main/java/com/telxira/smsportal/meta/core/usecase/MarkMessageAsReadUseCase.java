package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MarkMessengerMessageAsReadRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MarkWhatsAppMessageAsReadRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class MarkMessageAsReadUseCase {

    private final WhatsAppClient whatsAppClient;
    private final MessengerClient messengerClient;

    public Mono<? extends MessageResponse> send(MetaMessage message) {
        switch (message.channel()) {
            case WHATSAPP -> {
                return whatsAppClient.sendMessage(buildWhatsAppRequest(message.phoneNumber(), message));
            }
            case MESSENGER -> {
                return messengerClient.sendMessage(buildMessengerRequest(message.phoneNumber(), message));
            }
            default -> {
                return Mono.empty();
            }
        }
    }

    private WhatsAppMessageRequest buildWhatsAppRequest(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(new MarkWhatsAppMessageAsReadRequest(message.metaMessageId()))
                .build();
    }

    private MessengerMessageRequest buildMessengerRequest(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return MessengerMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .senderId(phoneNumber.source())
                .message(new MarkMessengerMessageAsReadRequest(message.destination()))
                .build();
    }
}
