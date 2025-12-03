package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;

public interface MetaMessageBuilder {

    MetaMessage buildMessage(OutgoingMessageData inputData);

    boolean accept(OutgoingMessageData data);
}
