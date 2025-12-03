package com.telxira.smsportal.meta.outbound.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.expose.typed.WhatsAppInteractiveOutgoingMessageHistoryContentDto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;

@RequiredArgsConstructor
public class WhatsAppInteractiveOutgoingMessageHistoryContentBuilder
        implements MetaMessageHistoryContentBuilder {

    private final ObjectMapper objectMapper;

    @Override
    @SneakyThrows
    public MetaMessageHistoryDto.MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaInteractiveMessage interactive = (MetaInteractiveMessage) message;
        OutgoingInteractiveMessageDataPayload.Interactive payload = objectMapper.readValue(
                interactive.jsonContent(), OutgoingInteractiveMessageDataPayload.Interactive.class
        );
        return WhatsAppInteractiveOutgoingMessageHistoryContentDto.builder()
                .action(payload.action())
                .type(payload.type())
                .header(payload.header())
                .body(payload.body())
                .footer(payload.footer())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message.channel() == WHATSAPP
                && message instanceof MetaInteractiveMessage
                && message.direction() == OUTGOING;
    }
}
