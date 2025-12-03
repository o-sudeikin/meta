package com.telxira.smsportal.meta.outbound.meta.message;

import lombok.SneakyThrows;

import java.net.URL;
import java.util.UUID;

public class ExternalMediaMessageLinkBuilder {

    private final URL publicMediaEndpoint;

    @SneakyThrows
    public ExternalMediaMessageLinkBuilder(String publicMediaEndpoint) {
        this.publicMediaEndpoint = new URL(publicMediaEndpoint);
    }

    public String buildExternalLink(UUID messageExternalId) {
        return publicMediaEndpoint + "/" + messageExternalId;
    }

    public String buildExternalLink(UUID messageExternalId, UUID attachmentId) {
        return buildExternalLink(messageExternalId) + "/" + attachmentId;
    }
}
