package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import lombok.Getter;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.BUTTON;

@ToString(callSuper = true)
@Getter
public class IncomingButtonMessageDataPayload
        extends TypedMessagePayload
        implements IncomingMessageData.Payload {

    private final Button button;

    public IncomingButtonMessageDataPayload(Button button) {
        super(BUTTON);
        this.button = button;
    }

    public record Button(
            String payload,
            String text){
        // empty by design
    }
}
