package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
interface PricingJpaRepository extends JpaRepository<Pricing, Long> {

    @Query("""
                from Pricing p where 
                    p.businessAccountId = ?1 
                        and ((p.schedule.startDate <= ?3 and p.schedule.endDate is null) 
                            or ((p.schedule.startDate between ?2 and ?3) or (p.schedule.endDate between ?2 and ?3)) 
                                or p.schedule.startDate <= ?2 and p.schedule.endDate >= ?3)
            """)
    List<Pricing> findAllPricesUsedInPeriodByBusinessAccountId(String businessAccountId, LocalDate startDate, LocalDate endDate);

    List<Pricing> findByBusinessAccountId(String businessAccountId);

    @Query("""
            from Pricing p
            where p.country = ?1
            and p.businessAccountId = ?2
            and p.schedule.startDate <= ?3 and (p.schedule.endDate >= ?4 OR p.schedule.endDate is null)""")
    Optional<Pricing> findActiveForPeriodByCountryAndBusinessAccountId(
            Country country, String businessAccountId, LocalDate startTime, LocalDate endTime);

    @Query("""
            from Pricing p
            where p.businessAccountId = ?1
            and p.schedule.startDate <= ?2 and (p.schedule.endDate >= ?3 OR p.schedule.endDate is null)""")
    List<Pricing> findActiveForBusinessAccountId(String businessAccountId,
                                                 LocalDate startTime, LocalDate endTime);

    @Query("from Pricing p where p.country = ?1 and p.businessAccountId = ?2")
    List<Pricing> findByCountryAndBusinessAccountId(Country country, String businessAccountId);

    @Query("""
                    select distinct p from Pricing p
                        join p.pricingTiers pt
                        join pt.ranges t
                    where t.id in :tierRangeIds
            """)
    List<Pricing> findAllByTierRangeIds(Set<Long> tierRangeIds);
}
