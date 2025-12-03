package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
interface BannedCountryJpaRepository extends JpaRepository<BannedCountry, Long> {

    boolean existsByCountryAndBusinessAccountId(Country country, String businessAccountId);

    @Query("select b from BannedCountry b where b.businessAccountId = ?1 order by b.country.callingCode")
    List<BannedCountry> findAllByBusinessAccountId(String businessAccountId);

    void deleteByCountryAndBusinessAccountId(Country country, String businessAccountId);

    void deleteAll();
}
