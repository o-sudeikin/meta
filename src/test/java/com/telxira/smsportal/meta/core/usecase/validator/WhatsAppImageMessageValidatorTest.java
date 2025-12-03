package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.ChannelMediaMessageValidatorTest;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppImageMessageValidator;
import com.telxira.smsportal.meta.expose.typed.ImageMessageDataPayload;

class WhatsAppImageMessageValidatorTest extends ChannelMediaMessageValidatorTest<ImageMessageDataPayload> {

    public WhatsAppImageMessageValidatorTest() {
        super(new WhatsAppImageMessageValidator(FILE_DOWNLOADER));
    }

    @Override
    protected ImageMessageDataPayload sampleValidMessage(String link) {
        return ImageMessageDataPayload.builder()
                .link(link)
                .build();
    }

    @Override
    protected String sampleValidContentType() {
        return "image/jpeg";
    }

}
