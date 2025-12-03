package com.telxira.smsportal.meta.core.vo;

import java.util.UUID;

public class AccountId {
    private final UUID accountId;

    private AccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public static AccountId of(UUID accountId) {
        return new AccountId(accountId);
    }

    public UUID value() {
        return accountId;
    }
}
