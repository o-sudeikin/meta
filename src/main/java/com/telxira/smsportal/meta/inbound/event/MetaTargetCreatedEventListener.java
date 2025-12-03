package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.CloudEventType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.expose.MetaTargetCreatedData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;

@Slf4j
@RequiredArgsConstructor
public class MetaTargetCreatedEventListener {

    private final MessagingSystem messagingSystem;
    private final String coreEventsQueueRoutingKey;

    @EventListener
    public void handleMetaTargetCreated(MetaTargetCreatedEvent event) {
        log.info("Handling MetaTargetCreatedEvent");
        var metaTargetCreatedData = MetaTargetCreatedData.fromEvent(event);

        messagingSystem.send(coreEventsQueueRoutingKey, CloudEventType.TARGET_CREATED, metaTargetCreatedData);
    }
}
