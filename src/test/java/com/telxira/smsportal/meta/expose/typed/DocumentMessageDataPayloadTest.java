package com.telxira.smsportal.meta.expose.typed;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.DOCUMENT;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DocumentMessageDataPayloadTest {

    @Test
    public void shouldSetTypeAndInitializeFieldsCorrectlyForValidParameters() {
        // given
        String id = "123";
        String link = "https://example.com/document.pdf";
        String caption = "Document caption";
        String filename = "document.pdf";

        // when
        DocumentMessageDataPayload payload = DocumentMessageDataPayload.builder()
                .id(id)
                .link(link)
                .caption(caption)
                .filename(filename)
                .build();

        // then
        var expectedMedia = List.of(
                MediaAttachmentData.builder()
                        .link(link)
                        .caption(caption)
                        .filename(filename)
                        .build()
        );

        assertEquals(DOCUMENT, payload.getType());
        assertEquals(id, payload.getId());
        assertEquals(link, payload.getLink());
        assertEquals(caption, payload.getCaption());
        assertEquals(filename, payload.getFilename());
        assertEquals(expectedMedia, payload.getMedia());
    }
}
