package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.SetupPricingTierRangeRequest;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Validated
@Component
@RequiredArgsConstructor
public class SetupPricingTierRangeUseCase {
    private final DictionaryDialCodesRepository dialCodesRepository;
    private final PricingTierRangeRepository tierRangeRepository;
    private final PricingTierRangeConflictDetectionUseCase tierRangeConflictDetectionUseCase;

    @Transactional
    public Mono<List<PricingTierRangeDto>> setup(@Valid SetupPricingTierRangeRequest request) {
        Set<String> callingCodes = request.countries().stream()
                .map(country -> String.valueOf(country.callingCode()))
                .collect(Collectors.toSet());
        List<DictionaryDialCode> dialCodes = dialCodesRepository.findAlLByDialCodes(callingCodes);
        //distinct dial codes by calling code to exclude duplicates with +1 code
        dialCodes = new ArrayList<>(dialCodes.stream()
                .collect(
                        Collectors.toMap(
                                DictionaryDialCode::getDialCode,
                                Function.identity(),
                                (o, o2) -> o,
                                LinkedHashMap::new))
                .values());
        if (dialCodes.isEmpty()) {
            return Mono.error(new CountryNotFoundException("Country not found"));
        }

        //1. check if in existing tier ranges list we do not have overlapping stuff
        //2. find all tier ranges for given countries and category for given date range
        //3. if existing tier range does have end date - validate if it does not overlap with new tier range
        //4. if existing tiers do have end date - change end date of the existing tier ranges for request.endDate - 1day
        Set<Country> countries = new HashSet<>(request.countries());
        Set<PricingTierCategory> categories = request.tierRangeData().keySet();
        List<PricingTierRange> allByCategories = tierRangeRepository.findAllByCountriesAndCategories(countries, categories);

        try {
            boolean conflictDetected = tierRangeConflictDetectionUseCase.checkForConflictOnCreation(request.tierRangeData(), allByCategories, request.schedule().validFrom());
            if (conflictDetected) {
                return Mono.error(new PricingTierRangeException("Pricing tier range conflicts detected"));
            }
        } catch (PricingTierRangeException e) {
            return Mono.error(e);
        }

        for (PricingTierRange range : allByCategories) {
            if (range.getSchedule().validTo() == null) {
                try {
                    range.setSchedule(new TiersSchedule(range.getSchedule().validFrom(), request.schedule().validFrom().minusDays(1)));
                } catch (IllegalArgumentException e) {
                    return Mono.error(new PricingTierRangeException("Pricing tier range schedule invalid for: " + range));
                }
            }
        }
        tierRangeRepository.saveAll(allByCategories);

        List<PricingTierRange> rangesToSave = new ArrayList<>();

        dialCodes.forEach(dialCode ->
                request.tierRangeData().forEach((category, tierDataList) ->
                        tierDataList.forEach(tierRangeData -> {
                            PricingTierRange rangeToSave = new PricingTierRange();
                            rangeToSave.setCountry(new Country(Integer.parseInt(dialCode.getDialCode())));
                            rangeToSave.setName(tierRangeData.name());
                            rangeToSave.setLower(tierRangeData.lower());
                            rangeToSave.setUpper(tierRangeData.useUpperMax() ? null : tierRangeData.upper());
                            rangeToSave.setUseUpperMax(tierRangeData.useUpperMax());
                            rangeToSave.setCategory(category);
                            rangeToSave.setTierType(tierRangeData.lower() == 0 ? PricingTierRange.TierType.LIST : PricingTierRange.TierType.TIER);
                            rangeToSave.setSchedule(request.schedule());
                            rangesToSave.add(rangeToSave);
                        })));
        List<PricingTierRange> savedRanges = tierRangeRepository.saveAll(rangesToSave);
        return Mono.fromCallable(() ->
                savedRanges.stream().map(PricingTierRangeDto::from).toList());
    }

}