package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.expose.StatusType;

import java.time.Instant;

public record MetaMessageStatusEvent (
        ChannelType channelType,
        String messageId,
        String trackingData,
        StatusType status,
        Instant timestamp) {}
