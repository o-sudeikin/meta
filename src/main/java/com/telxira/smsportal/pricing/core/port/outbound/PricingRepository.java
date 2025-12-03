package com.telxira.smsportal.pricing.core.port.outbound;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.RetrieveActivePricingForCountryQuery;
import com.telxira.smsportal.pricing.core.model.RetrieveAllPricingByCountryQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PricingRepository {

    Pricing save(Pricing pricing);

    Optional<Pricing> findById(Long id);

    List<Pricing> saveAll(List<Pricing> pricing);

    Optional<Pricing> findActivePricingByCountry(RetrieveActivePricingForCountryQuery query);

    List<Pricing> findAll(RetrieveAllPricingByCountryQuery query);

    List<Pricing> findByCountryAndBusinessAccountId(Country country, String businessAccountId);

    List<Pricing> findByBusinessAccountId(String businessAccountId);

    List<Pricing> findAllPricesUsedInPeriodByBusinessAccountId(String businessAccountId, LocalDate startDate, LocalDate endDate);

    List<Pricing> findActiveForBusinessAccountId(String businessAccountId);

    List<Pricing> findByTierRanges(Set<Long> tierRangeId);

    void deleteAll();

    void deleteById(Long id);
}
