package com.telxira.smsportal.meta.outbound.meta.message;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.TextMessageDataPayload;
import org.springframework.stereotype.Service;

@Service
public class MetaTextMessageBuilder implements MetaMessageBuilder {

    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        TextMessageDataPayload text = (TextMessageDataPayload) data.getMessage();
        return MetaTextMessage.builder()
                .externalId(data.getMessageId())
                .text(text.getText())
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.TEXT.equals(data.getMessage().getType());
    }
}
