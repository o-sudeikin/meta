package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.core.model.BanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.model.PricingAlreadyBannedForSelectedCountryException;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.security.auth.login.AccountNotFoundException;

@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class BanPricingForCountryUseCase {

    private final BannedCountryRepository bannedCountryRepository;
    private final MetaAccountRepository metaAccountRepository;

    @Transactional
    public Long banPricingForCountry(@Valid BanPricingForCountryCommand cmd) throws AccountNotFoundException {
        if (metaAccountRepository.findByBusinessAccountId(cmd.businessAccountId()).isEmpty()) {
            throw new AccountNotFoundException("Account not found");
        }
        verifyCountryNotBannedAlready(cmd);
        var pricing = toPricingBannedCountry(cmd);

        log.info(
                "Pricing banned for country [{}] for business account [{}]",
                pricing.getCountry(), pricing.getBusinessAccountId());

        return bannedCountryRepository.save(pricing).getId();
    }

    private void verifyCountryNotBannedAlready(BanPricingForCountryCommand cmd) {
        var query = new CheckCountryBannedFromPricingQuery(cmd.country(), cmd.businessAccountId());

        if (bannedCountryRepository.existsForCountry(query)) {
            throw new PricingAlreadyBannedForSelectedCountryException(cmd.country(), cmd.businessAccountId());
        }
    }

    private static BannedCountry toPricingBannedCountry(BanPricingForCountryCommand cmd) {
        return BannedCountry.builder()
                .country(cmd.country())
                .businessAccountId(cmd.businessAccountId())
                .build();
    }
}
