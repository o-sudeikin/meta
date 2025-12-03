package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Action;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Body;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Footer;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.InteractiveType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.INTERACTIVE;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class OutgoingInteractiveMessageDataPayload
        extends TypedMessagePayload
        implements OutgoingMessageData.Payload {

    private Interactive interactive;

    @Builder
    private OutgoingInteractiveMessageDataPayload(
            InteractiveType type, Action action, Header header, Body body, Footer footer
    ) {
        super(INTERACTIVE);
        this.interactive = new Interactive(type, action, header, body, footer);
    }

    public record Interactive(
            InteractiveType type,
            Action action,
            Header header,
            Body body,
            Footer footer
    ) {
        // empty by design
    }
}
