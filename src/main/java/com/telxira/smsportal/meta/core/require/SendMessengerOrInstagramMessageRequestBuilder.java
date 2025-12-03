package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;

public interface SendMessengerOrInstagramMessageRequestBuilder {

    MessengerMessageRequest buildRequest(MetaMessage message);

    boolean accept(MetaMessage message);
}
