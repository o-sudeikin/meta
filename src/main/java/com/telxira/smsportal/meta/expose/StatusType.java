package com.telxira.smsportal.meta.expose;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;


@Accessors(fluent = true)
@RequiredArgsConstructor
public enum StatusType implements Encodable {

    REJECTED("rejected", -1),
    PREPARED("prepared", 0),
    NEW("new", 1),
    SENT("sent", 2),
    PARTIALLY_DELIVERED("partially_delivered", 3),
    DELIVERED("delivered", 4),
    READ("read", 6),
    FAILED("failed", 5),
    TTL_EXPIRED("ttl_expired", 7);

    private final String code;
    @Getter
    private final int order;

    public String encode() {
        return code;
    }

    public static StatusType decode(String code) {
        return Encodable.Decoder.decode(
                StatusType.class, code,
                () -> new IllegalArgumentException("Unknown status = " + code)
        );
    }
}
