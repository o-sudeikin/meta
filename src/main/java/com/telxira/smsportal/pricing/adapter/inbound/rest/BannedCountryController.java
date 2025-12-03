package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.pricing.core.model.BanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.usecase.BanPricingForCountryUseCase;
import com.telxira.smsportal.pricing.core.usecase.RetrieveAllCountriesBannedFromPricingUseCase;
import com.telxira.smsportal.pricing.core.usecase.UnbanPricingForCountryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/api/pricing/{businessAccountId}/country/banned")
@RequiredArgsConstructor
class BannedCountryController {

    private final BanPricingForCountryUseCase banPricingForCountryUseCase;
    private final RetrieveAllCountriesBannedFromPricingUseCase retrieveAllCountriesBannedFromPricingUseCase;
    private final UnbanPricingForCountryUseCase unbanPricingForCountryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @PostMapping("/{country}")
    Mono<Void> banPricingForCountry(
            @PathVariable String businessAccountId,
            @PathVariable Country country) throws AccountNotFoundException {
        var cmd = new BanPricingForCountryCommand(country, businessAccountId);
        banPricingForCountryUseCase.banPricingForCountry(cmd);

        return Mono.empty();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping
    Mono<List<BannedCountry>> retrieveAllBannedCountries(@PathVariable String businessAccountId) {
        var query = new RetrieveAllBannedCountriesQuery(businessAccountId);

        return Mono.just(
                retrieveAllCountriesBannedFromPricingUseCase.retrieveAllCountriesBannedFromPricing(query));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @DeleteMapping("/{country}")
    Mono<Void> unbanPricingForCountry(
            @PathVariable String businessAccountId,
            @PathVariable Country country) {
        var cmd = new UnbanPricingForCountryCommand(country, businessAccountId);
        unbanPricingForCountryUseCase.unbanPricingForCountry(cmd);

        return Mono.empty();
    }
}
