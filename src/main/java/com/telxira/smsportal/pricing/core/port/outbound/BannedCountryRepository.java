package com.telxira.smsportal.pricing.core.port.outbound;

import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;

import java.util.List;

public interface BannedCountryRepository {

    BannedCountry save(BannedCountry bannedCountry);

    boolean existsForCountry(CheckCountryBannedFromPricingQuery query);

    List<BannedCountry> findAll(RetrieveAllBannedCountriesQuery query);

    void delete(UnbanPricingForCountryCommand cmd);

    void deleteAll();
}
