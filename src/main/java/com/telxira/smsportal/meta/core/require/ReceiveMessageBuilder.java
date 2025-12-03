package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;

public interface ReceiveMessageBuilder {

    MetaMessage buildMessage(Message message);

    MessageType getMessageType();
}
