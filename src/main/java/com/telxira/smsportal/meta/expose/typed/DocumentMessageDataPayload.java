package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.DOCUMENT;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class DocumentMessageDataPayload
        extends MediaMessageDataPayload
        implements OutgoingMessageData.Payload, IncomingMessageData.Payload {

    @Builder
    private DocumentMessageDataPayload(
            String id,
            String link,
            String caption,
            String filename
    ) {
        super(DOCUMENT, id, link, caption, filename, null);
    }
}
