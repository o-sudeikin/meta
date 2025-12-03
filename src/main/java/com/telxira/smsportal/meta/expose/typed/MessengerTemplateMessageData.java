package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEMPLATE_MESSENGER;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class MessengerTemplateMessageData extends TypedMessagePayload implements OutgoingMessageData.Payload {

    private MessengerTemplateMessageDataPayload payload;

    @Builder
    private MessengerTemplateMessageData(MessengerTemplateMessageDataPayload payload) {
        super(TEMPLATE_MESSENGER);
        this.payload = payload;
    }
}
