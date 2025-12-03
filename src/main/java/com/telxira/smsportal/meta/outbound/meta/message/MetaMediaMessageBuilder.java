package com.telxira.smsportal.meta.outbound.meta.message;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class MetaMediaMessageBuilder {
    protected final ExternalMediaMessageLinkBuilder linkBuilder;
}
