package com.telxira.smsportal.meta.outbound.meta.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetaInteractiveMessageBuilder implements MetaMessageBuilder {

    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        OutgoingInteractiveMessageDataPayload interactive = (OutgoingInteractiveMessageDataPayload) data.getMessage();
        return MetaInteractiveMessage.builder()
                .externalId(data.getMessageId())
                .jsonContent(objectMapper.writeValueAsString(interactive.getInteractive()))
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.INTERACTIVE.equals(data.getMessage().getType());
    }
}
