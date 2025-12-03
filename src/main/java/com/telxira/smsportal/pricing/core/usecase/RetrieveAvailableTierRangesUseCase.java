package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeSummaryInfo;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RetrieveAvailableTierRangesUseCase {
    private final PricingTierRangeRepository pricingTierRangeRepository;

    public Mono<TierRangeSummaryInfo> retrieveAvailableTierRanges(List<Integer> callingCodes) {
        Set<Country> countriesByCallingCodes = callingCodes.stream()
                .map(Country::new)
                .collect(Collectors.toSet());
        List<PricingTierRange> tierRanges = pricingTierRangeRepository.findAllByCountriesAvailable(countriesByCallingCodes, LocalDate.now());
        Map<Country, List<PricingTierRange>> collect = tierRanges.stream()
                .collect(Collectors.groupingBy(PricingTierRange::getCountry));

        Map<Integer, List<TierRangeSummaryInfo.Element>> countries = new HashMap<>();
        for (Map.Entry<Country, List<PricingTierRange>> entry : collect.entrySet()) {
            Map<TiersSchedule, List<PricingTierRange>> bySchedule = entry.getValue().stream()
                    .collect(Collectors.groupingBy(PricingTierRange::getSchedule));

            List<TierRangeSummaryInfo.Element> elements = bySchedule.keySet().stream()
                    .map(schedule -> {
                        var status = PricingTierRangeDto.assigneeTierRangeStatus(schedule.validFrom(), schedule.validTo());
                        return new TierRangeSummaryInfo.Element(status, schedule);
                    }).toList();
            countries.put(entry.getKey().callingCode(), elements);
        }

        return Mono.just(new TierRangeSummaryInfo(countries));
    }
}
