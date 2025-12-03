package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Interactive.ButtonReply;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Interactive.ListReply;
import lombok.Getter;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.INTERACTIVE;

@ToString(callSuper = true)
@Getter
public class IncomingInteractiveMessageDataPayload
        extends TypedMessagePayload
        implements IncomingMessageData.Payload {

    private final Interactive interactive;

    public IncomingInteractiveMessageDataPayload(Interactive interactive) {
        super(INTERACTIVE);
        this.interactive = interactive;
    }

    public record Interactive(
            ListReply listReply,
            String type,
            ButtonReply buttonReply
    ) {
        // empty by design
    }
}
