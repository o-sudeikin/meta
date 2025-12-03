package com.telxira.smsportal.meta.expose.typed;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.IMAGE;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class ImageMessageDataPayload extends MediaMessageDataPayload {

    @Builder
    private ImageMessageDataPayload(
            String id, String link, String caption, List<MediaAttachmentData> media
    ) {
        super(IMAGE, id, link, caption, null, media);
    }
}
