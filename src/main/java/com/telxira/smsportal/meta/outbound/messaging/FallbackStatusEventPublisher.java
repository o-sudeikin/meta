package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;

public interface FallbackStatusEventPublisher {
    void send(MetaMessageStatusEvent message);
}
