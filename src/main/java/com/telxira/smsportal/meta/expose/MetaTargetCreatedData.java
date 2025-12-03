package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.inbound.event.MetaTargetCreatedEvent;

import java.util.UUID;

public record MetaTargetCreatedData(
        ChannelType channel,
        String appId,
        UUID tenantId,
        UUID accountId,
        UUID targetId,
        String destination,
        Long createdTime
) implements MessagingSystem.QueueMessage {

    public static MetaTargetCreatedData fromEvent(MetaTargetCreatedEvent event) {
        var target = event.target();
        var phoneNumber = target.phoneNumber();
        var account = target.phoneNumber().account();

        return new MetaTargetCreatedData(account.channel(), account.appId(),
                account.tenant().getExternalId(), phoneNumber.externalId(),
                target.externalId(), target.destination(), target.createdAt().toEpochMilli());
    }
}
