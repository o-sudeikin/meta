package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.ChannelMediaMessageValidatorTest;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppVideoMessageValidator;
import com.telxira.smsportal.meta.expose.typed.VideoMessageDataPayload;

class WhatsAppVideoMessageValidatorTest extends ChannelMediaMessageValidatorTest<VideoMessageDataPayload> {

    public WhatsAppVideoMessageValidatorTest() {
        super(new WhatsAppVideoMessageValidator(FILE_DOWNLOADER));
    }

    @Override
    protected VideoMessageDataPayload sampleValidMessage(String link) {
        return VideoMessageDataPayload.builder()
                .link(link)
                .build();
    }

    @Override
    protected String sampleValidContentType() {
        return "video/mp4";
    }
}
