package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.adapter.outbound.specification.PricingTierRangeSpecification;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTier;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class PricingTierRangeJpaRepositoryAdapter implements PricingTierRangeRepository {
    private final PricingTierRangeJpaRepository jpaRepository;

    @Override
    public List<PricingTierRange> saveAll(List<PricingTierRange> pricingTierRanges) {
        return jpaRepository.saveAll(pricingTierRanges);
    }

    @Override
    public PricingTierRange save(PricingTierRange pricingTierRange) {
        return jpaRepository.save(pricingTierRange);
    }

    @Override
    public Optional<PricingTierRange> findActiveById(Long id) {
        return jpaRepository.findByIdActive(id, LocalDate.now());
    }

    @Override
    public Optional<PricingTierRange> findByIdAndFuture(Long id) {
        return jpaRepository.findByIdAndFuture(id, LocalDate.now());
    }

    @Override
    public List<PricingTierRange> findAllByIdIn(List<Long> ids) {
        return jpaRepository.findAllByIdIn(ids);
    }

    @Override
    public List<PricingTierRange> findAllByNamesAndCategoriesForDates(Set<String> names, Set<PricingTierCategory> categories, LocalDate startDate, LocalDate endDate) {
        return jpaRepository.findAllByNamesAndCategoriesForDates(names, categories, startDate, endDate);
    }

    @Override
    public List<PricingTierRange> findAllActiveByNamesCategoriesCallingCode(Set<String> names, Set<PricingTierCategory> categories, Integer callingCode) {
        return jpaRepository.findAllByCategoriesNamesCallingCodeActive(categories, names, LocalDate.now());
    }

    @Override
    public List<PricingTierRange> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<PricingTierRange> findAllByCodesAndValidityBetween(Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo) {
        return jpaRepository.findAll(PricingTierRangeSpecification.byValidDateBetweenAndCountries(callingCodes, validFrom, validTo));
    }

    @Override
    public List<PricingTierRange> findAllByCodesAndValidity(Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo) {
        return jpaRepository.findAll(PricingTierRangeSpecification.byValidDateAndCountries(callingCodes, validFrom, validTo));
    }

    @Override
    public List<PricingTierRange> findAllByCountriesAndCategories(Set<Country> countries, Set<PricingTierCategory> categories) {
        return jpaRepository.findAllByCountriesAndCategories(countries, categories);
    }

    @Override
    public void delete(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByIds(Set<Long> ids) {
        jpaRepository.deleteAllById(ids);
    }

    @Override
    public List<PricingTierRange> findAllInterferedByCountriesAndDate(Set<Country> countries, LocalDate dateToCheck) {
        return jpaRepository.findAllInterferedByCountriesAndDate(countries, dateToCheck);
    }

    @Override
    public List<PricingTierRange> findAllByCountriesAvailable(Set<Country> countries, LocalDate dateToCheck) {
        return jpaRepository.findAllByCountriesAvailable(countries, dateToCheck);
    }
}