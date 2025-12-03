package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEXT;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class TextMessageDataPayload
        extends TypedMessagePayload
        implements OutgoingMessageData.Payload, IncomingMessageData.Payload {

    private String text;

    @Builder
    private TextMessageDataPayload(String text) {
        super(TEXT);
        this.text = text;
    }
}
