package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MediaAttachmentDataTest {

    @Test
    public void shouldReturnMediaAttachmentDataWithLinkFieldSetToInputMediaAttachmentLinkField() {
        // given
        MediaAttachment attachment = MediaAttachment.builder()
                .link("https://example.com/image.jpg")
                .build();

        // when
        MediaAttachmentData result = MediaAttachmentData.from(attachment);

        // then
        assertEquals("https://example.com/image.jpg", result.link());
        assertNull(result.caption());
        assertNull(result.filename());
    }

    @Test
    public void shouldReturnListOfMediaAttachmentDataWhenGivenNonEmptyListOfMediaAttachments() {
        // given
        List<MediaAttachment> attachments = List.of(
                MediaAttachment.builder()
                        .id(UUID.randomUUID())
                        .type(MediaAttachmentType.IMAGE)
                        .originUrl("https://example.com/image.jpg")
                        .link("https://example.com/image.jpg")
                        .mimeType("image/jpeg")
                        .fileSize(1024L)
                        .build(),
                MediaAttachment.builder()
                        .id(UUID.randomUUID())
                        .type(MediaAttachmentType.VIDEO)
                        .originUrl("https://example.com/video.mp4")
                        .link("https://example.com/video.mp4")
                        .mimeType("video/mp4")
                        .fileSize(2048L)
                        .build()
        );

        // when
        List<MediaAttachmentData> results = MediaAttachmentData.from(attachments);

        // then
        List<MediaAttachmentData> expectedResults = List.of(
                MediaAttachmentData.builder().link("https://example.com/image.jpg").build(),
                MediaAttachmentData.builder().link("https://example.com/video.mp4").build()
        );

        assertEquals(expectedResults, results);
    }
}
