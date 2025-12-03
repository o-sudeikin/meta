package com.telxira.smsportal.meta.expose.typed;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.VIDEO;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class VideoMessageDataPayload extends MediaMessageDataPayload {

    @Builder
    private VideoMessageDataPayload(String id, String link, String caption) {
        super(VIDEO, id, link, caption, null, null);
    }
}
