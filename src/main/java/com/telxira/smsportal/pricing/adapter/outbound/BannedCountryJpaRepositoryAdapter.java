package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class BannedCountryJpaRepositoryAdapter implements BannedCountryRepository {

    private final BannedCountryJpaRepository bannedCountryJpaRepository;

    @Override
    public BannedCountry save(BannedCountry bannedCountry) {
        return bannedCountryJpaRepository.save(bannedCountry);
    }

    @Override
    public boolean existsForCountry(CheckCountryBannedFromPricingQuery query) {
        return bannedCountryJpaRepository.existsByCountryAndBusinessAccountId(query.country(), query.businessAccountId());
    }

    @Override
    public List<BannedCountry> findAll(RetrieveAllBannedCountriesQuery query) {
        return bannedCountryJpaRepository.findAllByBusinessAccountId(query.businessAccountId());
    }

    @Override
    public void delete(UnbanPricingForCountryCommand cmd) {
        bannedCountryJpaRepository.deleteByCountryAndBusinessAccountId(cmd.country(), cmd.businessAccountId());
    }

    @Override
    public void deleteAll() {
        bannedCountryJpaRepository.deleteAll();
    }

}
