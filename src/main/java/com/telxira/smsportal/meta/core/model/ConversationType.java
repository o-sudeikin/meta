package com.telxira.smsportal.meta.core.model;

public enum ConversationType {

    FREE_ENTRY,
    FREE_TIER,
    REGULAR,
    ;

    public boolean isFree() {
        return this == FREE_ENTRY || this == FREE_TIER;
    }
}
