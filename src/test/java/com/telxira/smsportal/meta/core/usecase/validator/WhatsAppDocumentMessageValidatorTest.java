package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.ChannelMediaMessageValidatorTest;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppDocumentMessageValidator;
import com.telxira.smsportal.meta.expose.typed.DocumentMessageDataPayload;

class WhatsAppDocumentMessageValidatorTest extends ChannelMediaMessageValidatorTest<DocumentMessageDataPayload> {

    public WhatsAppDocumentMessageValidatorTest() {
        super(new WhatsAppDocumentMessageValidator(FILE_DOWNLOADER));
    }

    @Override
    protected DocumentMessageDataPayload sampleValidMessage(String link) {
        return DocumentMessageDataPayload.builder()
                .link(link)
                .build();
    }

    @Override
    protected String sampleValidContentType() {
        return "application/pdf";
    }
}
