package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.RetrieveActivePricingForCountryQuery;
import com.telxira.smsportal.pricing.core.model.RetrieveAllPricingByCountryQuery;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class PricingJpaRepositoryAdapter implements PricingRepository {
    private final PricingJpaRepository pricingRepository;

    @Override
    public Pricing save(Pricing pricing) {
        return pricingRepository.save(pricing);
    }

    @Override
    public Optional<Pricing> findById(Long id) {
        return pricingRepository.findById(id);
    }

    @Override
    public List<Pricing> saveAll(List<Pricing> pricingList) {
        return pricingRepository.saveAll(pricingList);
    }

    @Override
    public Optional<Pricing> findActivePricingByCountry(RetrieveActivePricingForCountryQuery query) {
        var currentTime = LocalDate.now();

        return pricingRepository.findActiveForPeriodByCountryAndBusinessAccountId(
                query.country(), query.businessAccountId(), currentTime, currentTime);
    }

    @Override
    public List<Pricing> findActiveForBusinessAccountId(String businessAccountId) {
        var currentTime = LocalDate.now();
        return pricingRepository.findActiveForBusinessAccountId(businessAccountId, currentTime, currentTime);
    }

    @Override
    public List<Pricing> findByTierRanges(Set<Long> tierRangeIds) {
        return pricingRepository.findAllByTierRangeIds(tierRangeIds);
    }

    @Override
    public List<Pricing> findAll(RetrieveAllPricingByCountryQuery query) {
        return pricingRepository.findByCountryAndBusinessAccountId(query.country(), query.businessAccountId());
    }

    @Override
    public List<Pricing> findByCountryAndBusinessAccountId(Country country, String businessAccountId) {
        return pricingRepository.findByCountryAndBusinessAccountId(country, businessAccountId);
    }

    @Override
    public List<Pricing> findAllPricesUsedInPeriodByBusinessAccountId(String businessAccountId, LocalDate startDate, LocalDate endDate) {
        return pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, startDate, endDate);
    }

    public List<Pricing> findByBusinessAccountId(String businessAccountId) {
        return pricingRepository.findByBusinessAccountId(businessAccountId);
    }

    @Override
    public void deleteAll() {
        pricingRepository.deleteAll();
    }

    @Override
    public void deleteById(Long id) {
        pricingRepository.deleteById(id);
    }

}
