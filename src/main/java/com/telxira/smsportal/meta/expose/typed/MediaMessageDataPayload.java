package com.telxira.smsportal.meta.expose.typed;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_EMPTY;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public abstract class MediaMessageDataPayload
        extends TypedMessagePayload
        implements OutgoingMessageData.Payload, IncomingMessageData.Payload {

    private String id;

    @JsonProperty("mediaUrl")
    private String link;

    private String caption;

    private String filename;

    @JsonInclude(NON_EMPTY)
    private List<MediaAttachmentData> media;

    protected MediaMessageDataPayload(
            MessageType type,
            String id,
            String link,
            String caption,
            String filename,
            List<MediaAttachmentData> media
    ) {
        super(type);
        this.id = id;
        this.link = link;
        this.caption = caption;
        this.filename = filename;
        this.media = isNotEmpty(media) ? media : List.of(
                MediaAttachmentData.builder()
                        .link(link)
                        .caption(caption)
                        .filename(filename)
                        .build()
        );
    }
}
