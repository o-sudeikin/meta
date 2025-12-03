package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.ActivePricingRepository;
import com.telxira.smsportal.meta.core.require.BannedCountryRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import lombok.RequiredArgsConstructor;

import java.util.Set;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.accepted;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.rejected;
import static com.telxira.smsportal.meta.core.util.CheckPhoneNumberBlock.isNumberBlocked;

@RequiredArgsConstructor
public class PricingCheckUseCase implements MessageChecker {

    private final MetaAccountRepository metaAccountRepository;
    private final ActivePricingRepository activePricingRepository;
    private final BannedCountryRepository bannedCountryRepository;

    @Override
    public Set<MessageDirection> directions() {
        return Set.of(MessageDirection.OUTGOING);
    }

    @Override
    public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return isCountryBanned(message)
                || !hasPricingSetupForDestinationCountry(message)
                || isNumberBlocked(phoneNumber.phoneNumber()) ?
                rejected("No pricing setup or destination country banned for message [" + message.id() + "]; message will not be sent")
                : accepted();
    }

    private boolean isCountryBanned(MetaMessage message) {
        int callingCode = message.target().metaDestination().countryCode();
        UUID tenantExternalId = message.tenantExternalId();

        MetaAccount metaAccount = metaAccountRepository.findDefaultForTenant(tenantExternalId)
                .orElseThrow(
                        () -> new IllegalStateException(
                                "No default MetaAccount found for tenant: " + tenantExternalId));

        String businessAccountId = metaAccount.businessAccountId();
        if (businessAccountId == null) {
            throw new IllegalStateException(
                    "businessAccountId is null for tenant: " + tenantExternalId + ", callingCode: " + callingCode
            );
        }

        return bannedCountryRepository.isPricingBannedForCountry(callingCode, businessAccountId);
    }

    private boolean hasPricingSetupForDestinationCountry(MetaMessage message) {
        int callingCode = message.target().metaDestination().countryCode();
        var businessAccountId = metaAccountRepository.findDefaultForTenant(message.tenantExternalId())
                .map(MetaAccount::businessAccountId)
                .orElseThrow(IllegalStateException::new);

        return activePricingRepository.isPricingActiveForCountry(callingCode, businessAccountId);
    }
}
