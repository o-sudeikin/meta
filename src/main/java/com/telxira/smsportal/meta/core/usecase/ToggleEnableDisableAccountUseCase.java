package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ToggleEnableDisableAccountUseCase {

    private final MetaAccountRepository accountRepository;

    public Mono<MetaAccount> enableAccount(String businessAccountId) {
        return toggleDisableAccount(businessAccountId, false);
    }

    public Mono<MetaAccount> disableAccount(String businessAccountId) {
        return toggleDisableAccount(businessAccountId, true);
    }

    private Mono<MetaAccount> toggleDisableAccount(String businessAccountId, boolean isDisabled) {
        return Mono.justOrEmpty(
                accountRepository.findByBusinessAccountId(businessAccountId)
                        .map(account -> {
                            account.isDisabled(isDisabled);
                            account.status(isDisabled ? MetaAccountStatus.INACTIVE : MetaAccountStatus.ACTIVE);
                            return account;
                        })
                        .map(accountRepository::save)
        );
    }
}
