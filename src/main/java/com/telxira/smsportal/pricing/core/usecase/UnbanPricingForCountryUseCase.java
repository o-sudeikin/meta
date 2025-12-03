package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;

@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class UnbanPricingForCountryUseCase {

    private final BannedCountryRepository bannedCountryRepository;
    private final MetaAccountRepository metaAccountRepository;

    @Transactional
    public Mono<Void> unbanPricingForCountry(@Valid UnbanPricingForCountryCommand cmd) {
        if (metaAccountRepository.findByBusinessAccountId(cmd.businessAccountId()).isEmpty()) {
            return Mono.error(new AccountNotFoundException("Account not found"));
        }
        bannedCountryRepository.delete(cmd);

        log.info("Pricing unbanned for country [{}] for business account [{}]", cmd.country(), cmd.businessAccountId());
        return Mono.empty();
    }
}
