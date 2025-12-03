package com.telxira.smsportal.meta.outbound.meta.message;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExternalMediaMessageLinkBuilderTest {

    private final ExternalMediaMessageLinkBuilder linkBuilder = new ExternalMediaMessageLinkBuilder("https://example.com");

    @Test
    public void shouldBuildExternalLinkWithValidMessageExternalId() {
        // when
        String externalLink = linkBuilder.buildExternalLink(
                UUID.fromString("11112222-3333-4444-5555-666677778888")
        );

        // then
        assertEquals("https://example.com/11112222-3333-4444-5555-666677778888", externalLink);
    }

    @Test
    public void shouldBuildExternalLinkWithValidMessageExternalIdAndAttachmentId() {
        // when
        String externalLink = linkBuilder.buildExternalLink(
                UUID.fromString("11112222-3333-4444-5555-666677778888"),
                UUID.fromString("22223333-4444-5555-6666-777788889999")
        );
        // then
        assertEquals("https://example.com/11112222-3333-4444-5555-666677778888/22223333-4444-5555-6666-777788889999", externalLink);
    }
}
