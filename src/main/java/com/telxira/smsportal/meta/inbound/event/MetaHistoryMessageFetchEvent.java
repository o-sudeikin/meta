package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class MetaHistoryMessageFetchEvent {
    private final AccountId accountId;
    private final TargetId targetId;

    public static MetaHistoryMessageFetchEvent of(AccountId accountId, TargetId targetId) {
        return new MetaHistoryMessageFetchEvent(accountId, targetId);
    }
}
