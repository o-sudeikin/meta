package com.telxira.smsportal.meta.expose.typed;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.VIDEO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VideoMessageDataPayloadTest {

    @Test
    public void shouldCreateVideoMessageDataPayloadWithValidParameters() {
        // given
        String id = "123";
        String link = "https://example.com/video.mp4";
        String caption = "Test video";

        // when
        VideoMessageDataPayload payload = VideoMessageDataPayload.builder()
                .id(id)
                .link(link)
                .caption(caption)
                .build();

        // then
        var expectedMedia = List.of(
                MediaAttachmentData.builder()
                        .link(link)
                        .caption(caption)
                        .build()
        );

        assertEquals(VIDEO, payload.getType());
        assertEquals(id, payload.getId());
        assertEquals(link, payload.getLink());
        assertEquals(caption, payload.getCaption());
        assertNull(payload.getFilename());
        assertEquals(expectedMedia, payload.getMedia());
    }
}
