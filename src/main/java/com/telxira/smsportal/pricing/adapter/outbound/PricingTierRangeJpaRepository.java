package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PricingTierRangeJpaRepository extends JpaRepository<PricingTierRange, Long>, JpaSpecificationExecutor<PricingTierRange> {
    @Query("SELECT p FROM PricingTierRange p " +
            "where p.name in :names " +
            "and p.category in :categories " +
            "and p.schedule.validFrom <= :startDate " +
            "and (p.schedule.validTo IS NULL OR p.schedule.validTo >= :endDate)")
    List<PricingTierRange> findAllByNamesAndCategoriesForDates(Set<String> names, Set<PricingTierCategory> categories, LocalDate startDate, LocalDate endDate);

    @Query("SELECT p FROM PricingTierRange p where p.id = :id and (p.schedule.validTo IS NULL OR p.schedule.validTo >= :currentTime)")
    Optional<PricingTierRange> findByIdActive(@Param("id") Long id,
                                              @Param("currentTime") LocalDate currentTime);

    @Query("SELECT p FROM PricingTierRange p where p.name in :names and p.category in :categories and (p.schedule.validTo is null or p.schedule.validTo >= :currentTime)")
    List<PricingTierRange> findAllByCategoriesNamesCallingCodeActive(@Param("categories") Set<PricingTierCategory> categories,
                                                                     @Param("names") Set<String> names,
                                                                     @Param("currentTime") LocalDate currentTime);

    @Query("SELECT p FROM PricingTierRange p where p.id = :id and (p.schedule.validFrom >= :currentTime)")
    Optional<PricingTierRange> findByIdAndFuture(@Param("id") Long id,
                                                 @Param("currentTime") LocalDate currentTime);

    List<PricingTierRange> findAllByIdIn(Collection<Long> ids);

    @Query("select p From PricingTierRange p where p.country in :countries and p.category in :categories")
    List<PricingTierRange> findAllByCountriesAndCategories(Set<Country> countries, Set<PricingTierCategory> categories);

    @Query("SELECT p FROM PricingTierRange p " +
            "where p.country in :countries " +
            "and p.schedule.validFrom <= :dateToCheck " +
            "and (p.schedule.validTo IS NULL OR p.schedule.validTo >= :dateToCheck)")
    List<PricingTierRange> findAllInterferedByCountriesAndDate(@Param("countries") Set<Country> countries,
                                                               @Param("dateToCheck") LocalDate dateToCheck);

    @Query("SELECT p FROM PricingTierRange p " +
            "WHERE p.country in :countries " +
            "AND ((:dateToCheck >= p.schedule.validFrom AND p.schedule.validTo IS NULL) " +
            "OR (:dateToCheck BETWEEN p.schedule.validFrom AND p.schedule.validTo) " +
            "OR :dateToCheck <=p.schedule.validFrom)")
    List<PricingTierRange> findAllByCountriesAvailable(Set<Country> countries, LocalDate dateToCheck);
}
