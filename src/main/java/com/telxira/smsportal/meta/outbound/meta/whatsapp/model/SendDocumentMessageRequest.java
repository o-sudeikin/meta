package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.DOCUMENT;

@Getter
public class SendDocumentMessageRequest extends SendMessageRequest {

    private final Document document;

    @Builder
    public SendDocumentMessageRequest(String to, String documentId, String link, String caption, String filename) {
        super(to, DOCUMENT);
        this.document = new Document(documentId, link, filename, caption);
    }

    @Getter
    @AllArgsConstructor
    public static class Document {
        private String id;
        private String link;
        private String filename;
        private String caption;
    }
}
