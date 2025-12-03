package com.telxira.smsportal.meta.core.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CloudEventType {

    OUTGOING_MESSAGE("com.telxira.sms-portal.events.OutgoingMessage"),
    OUTGOING_MESSAGE_STATUS("com.telxira.sms-portal.events.OutgoingMessageStatus"),
    INCOMING_MESSAGE("com.telxira.sms-portal.events.IncomingMessage"),
    INCOMING_MESSAGE_STATUS("com.telxira.sms-portal.events.IncomingMessageStatus"),
    TARGET_CREATED("com.telxira.sms-portal.events.TargetCreated");

    private final String type;
}
