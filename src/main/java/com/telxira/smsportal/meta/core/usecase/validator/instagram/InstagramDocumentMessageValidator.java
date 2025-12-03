package com.telxira.smsportal.meta.core.usecase.validator.instagram;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;

public class InstagramDocumentMessageValidator extends ChannelMediaMessageValidator {

    public InstagramDocumentMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.INSTAGRAM;
    }

    @Override
    public MessageType messageType() {
        return MessageType.DOCUMENT;
    }

}
