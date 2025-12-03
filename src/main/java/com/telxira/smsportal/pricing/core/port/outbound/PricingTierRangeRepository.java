package com.telxira.smsportal.pricing.core.port.outbound;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PricingTierRangeRepository {

    PricingTierRange save(PricingTierRange pricingTierRange);

    List<PricingTierRange> saveAll(List<PricingTierRange> pricingTierRanges);

    Optional<PricingTierRange> findActiveById(Long id);

    Optional<PricingTierRange> findByIdAndFuture(Long id);

    List<PricingTierRange> findAllByIdIn(List<Long> ids);

    List<PricingTierRange> findAllByNamesAndCategoriesForDates(Set<String> names, Set<PricingTierCategory> categories, LocalDate startDate, LocalDate endDate);

    List<PricingTierRange> findAllActiveByNamesCategoriesCallingCode(Set<String> names, Set<PricingTierCategory> categories, Integer callingCode);

    List<PricingTierRange> findAll();

    List<PricingTierRange> findAllByCodesAndValidityBetween(Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo);

    List<PricingTierRange> findAllByCodesAndValidity(Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo);

    List<PricingTierRange> findAllByCountriesAndCategories(Set<Country> countries, Set<PricingTierCategory> categories);

    void delete(Long id);

    void deleteByIds(Set<Long> ids);

    List<PricingTierRange> findAllInterferedByCountriesAndDate(Set<Country> countries, LocalDate dateToCheck);

    List<PricingTierRange> findAllByCountriesAvailable(Set<Country> countries, LocalDate dateToCheck);
}