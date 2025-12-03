package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import reactor.core.publisher.Mono;

public interface MetaMessageSender {

    Mono<? extends MessageResponse> send(MetaMessage message);
}
