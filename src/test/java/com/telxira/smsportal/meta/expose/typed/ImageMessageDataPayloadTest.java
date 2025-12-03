package com.telxira.smsportal.meta.expose.typed;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.IMAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ImageMessageDataPayloadTest {

    @Test
    public void shouldCreateInstanceWithValidParametersAndSetPropertiesCorrectly() {
        // given
        String id = "123";
        String link = "https://example.com/image.jpg";
        String caption = "Test image";
        List<MediaAttachmentData> media = List.of(
                MediaAttachmentData.builder()
                        .link(link)
                        .caption(caption)
                        .build()
        );

        // when
        ImageMessageDataPayload payload = ImageMessageDataPayload.builder()
                .id(id)
                .link(link)
                .caption(caption)
                .media(media)
                .build();

        // then
        assertEquals(IMAGE, payload.getType());
        assertEquals(id, payload.getId());
        assertEquals(link, payload.getLink());
        assertEquals(caption, payload.getCaption());
        assertNull(payload.getFilename());
        assertEquals(media, payload.getMedia());
    }

    @Test
    public void shouldCreateInstanceWithValidParametersWithoutMediaAndSetPropertiesCorrectly() {
        // given
        String id = "123";
        String link = "https://example.com/image.jpg";
        String caption = "Test image";

        // when
        ImageMessageDataPayload payload = ImageMessageDataPayload.builder()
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

        assertEquals(IMAGE, payload.getType());
        assertEquals(id, payload.getId());
        assertEquals(link, payload.getLink());
        assertEquals(caption, payload.getCaption());
        assertNull(payload.getFilename());
        assertEquals(expectedMedia, payload.getMedia());
    }
}
