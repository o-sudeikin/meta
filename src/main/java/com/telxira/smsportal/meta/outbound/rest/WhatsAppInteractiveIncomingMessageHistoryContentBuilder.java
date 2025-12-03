package com.telxira.smsportal.meta.outbound.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import com.telxira.smsportal.meta.expose.typed.IncomingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.expose.typed.WhatsAppInteractiveIncomingMessageHistoryContentDto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;

@RequiredArgsConstructor
public class WhatsAppInteractiveIncomingMessageHistoryContentBuilder
        implements MetaMessageHistoryContentBuilder {

    private final ObjectMapper objectMapper;

    @Override
    @SneakyThrows
    public MetaMessageHistoryDto.MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaInteractiveMessage interactive = (MetaInteractiveMessage) message;
        IncomingInteractiveMessageDataPayload.Interactive payload = objectMapper.readValue(
                interactive.jsonContent(), IncomingInteractiveMessageDataPayload.Interactive.class
        );
        return WhatsAppInteractiveIncomingMessageHistoryContentDto.builder()
                .type(payload.type())
                .listReply(payload.listReply())
                .buttonReply(payload.buttonReply())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message.channel() == WHATSAPP
                && message instanceof MetaInteractiveMessage
                && message.direction() == INCOMING;
    }
}
