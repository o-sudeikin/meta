package com.telxira.smsportal.meta.core.vo;

import java.util.UUID;

public class TargetId {
    private final UUID targetId;

    private TargetId(UUID targetId) {
        this.targetId = targetId;
    }

    public static TargetId of(UUID targetId) {
        return new TargetId(targetId);
    }

    public UUID value() {
        return targetId;
    }
}
