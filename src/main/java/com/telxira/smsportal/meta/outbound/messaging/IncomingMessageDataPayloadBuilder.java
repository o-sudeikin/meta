package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;

public interface IncomingMessageDataPayloadBuilder {

    IncomingMessageData.Payload buildFrom(MetaMessage message);

    boolean accept(MetaMessage message);
}
