package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RetrievePricingTierRangesUseCase {
    private final PricingTierRangeRepository pricingTierRangeRepository;
    private final DictionaryDialCodesRepository dialCodesRepository;

    public Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> retrievePricingTierRanges(
            boolean customer,
            Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo) {
        List<DictionaryDialCode> dialCodes;

        if (callingCodes == null || callingCodes.isEmpty()) {
            dialCodes = dialCodesRepository.findAll();
        } else {
            Set<String> callingCodesStr = callingCodes.stream()
                    .map(String::valueOf)
                    .collect(Collectors.toSet());
            dialCodes = dialCodesRepository.findAlLByDialCodes(callingCodesStr);
        }
        List<PricingTierRange> ranges = pricingTierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo);

        Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>> resultMap = ranges.stream()
                .collect(Collectors.groupingBy(PricingTierRange::getCountry))
                .entrySet().stream()
                .collect(Collectors.toMap(entry -> {
                            Country key = entry.getKey();
                            Optional<DictionaryDialCode> dialCodeOpt = dialCodes.stream()
                                    .filter(dialCode -> dialCode.getDialCode().equals(String.valueOf(key.callingCode())))
                                    .findFirst();
                            if (dialCodeOpt.isEmpty()) {
                                throw new IllegalArgumentException("Country not found");
                            }

                            DictionaryDialCode dictionaryDialCode = dialCodeOpt.get();
                            //this is ugly, because this is raw comparison, but as long as we have CA and US under one
                            // umbrella
                            return Objects.equals(dictionaryDialCode.getDialCode(), "1")
                                    ? "USA/Canada"
                                    : dictionaryDialCode.getName();
                        },
                        entry -> {
                            Map<TierRangeStatus, List<PricingTierRangeDto>> groupedByStatus = entry.getValue().stream()
                                    .map(PricingTierRangeDto::from)
                                    .collect(Collectors.groupingBy(PricingTierRangeDto::status));
                            if (customer) {
                                return Map.of(TierRangeStatus.ACTIVE,
                                        groupedByStatus.getOrDefault(TierRangeStatus.ACTIVE, List.of()));
                            }
                            return groupedByStatus;
                        }));
        return Mono.just(resultMap);
    }
}