package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaDestinationFilterRepository;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import lombok.RequiredArgsConstructor;

import static com.telxira.smsportal.meta.core.model.DestinationFilteringMode.BLACKLIST;
import static com.telxira.smsportal.meta.core.model.DestinationFilteringMode.WHITELIST;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.accepted;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.rejected;

@RequiredArgsConstructor
public class DestinationFilteringCheckUseCase implements MessageChecker {

    private final MetaDestinationFilterRepository destinationFilterRepository;

    @Override
    public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return switch (phoneNumber.account().filteringMode()) {
            case BLACKLIST -> checkBlacklist(phoneNumber.account(), message.destination());
            case WHITELIST -> checkWhitelist(phoneNumber.account(), message.destination());
            default -> accepted();
        };
    }

    private CheckResult checkBlacklist(MetaAccount account, String destination) {
        return isNotBlacklisted(account, destination)
                ? accepted()
                : rejected("Destination " + destination + " is blacklisted");
    }

    private CheckResult checkWhitelist(MetaAccount account, String destination) {
        return isWhitelisted(account, destination)
                ? accepted()
                : rejected("Destination " + destination + " is not whitelisted");
    }

    private boolean isNotBlacklisted(MetaAccount account, String destination) {
        return !destinationFilterRepository.doesDestinationExist(account.id(), destination, BLACKLIST);
    }

    private boolean isWhitelisted(MetaAccount account, String destination) {
        return destinationFilterRepository.doesDestinationExist(account.id(), destination, WHITELIST);
    }

}
