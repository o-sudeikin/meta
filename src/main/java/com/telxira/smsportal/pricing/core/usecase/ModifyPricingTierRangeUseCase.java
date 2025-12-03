package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Validated
@Component
@RequiredArgsConstructor
public class ModifyPricingTierRangeUseCase {
    private final PricingTierRangeRepository tierRangeRepository;

    public Mono<PricingTierRangeDto> update(List<PricingTierRangeDto> pricingTierRangeDtos) {
        try {
            validateSingleCountryRequest(pricingTierRangeDtos);

            ModifyContext context = prepareModifyContext(pricingTierRangeDtos);
            validateNoOverlapping(context);
            updateAndSaveRanges(context);

            return Mono.empty();
        } catch (PricingTierRangeException | EntityNotFoundException e) {
            return Mono.error(e);
        }
    }

    private void validateSingleCountryRequest(List<PricingTierRangeDto> pricingTierRangeDtos) {
        Map<Integer, List<PricingTierRangeDto>> byCallingCode = pricingTierRangeDtos.stream()
                .collect(Collectors.groupingBy(PricingTierRangeDto::callingCode));
        if (byCallingCode.size() > 1) {
            throw new PricingTierRangeException("Price tier range update possible only for 1 country per request");
        }
    }

    private ModifyContext prepareModifyContext(List<PricingTierRangeDto> pricingTierRangeDtos) {
        Map<Integer, List<PricingTierRangeDto>> byCallingCode = pricingTierRangeDtos.stream()
                .collect(Collectors.groupingBy(PricingTierRangeDto::callingCode));

        //find all by given IDs
        List<PricingTierRange> mentionedRanges = tierRangeRepository.findAllByIdIn(
                pricingTierRangeDtos.stream().map(PricingTierRangeDto::id).toList());

        if (mentionedRanges.isEmpty()) {
            throw new EntityNotFoundException("Pricing tier ranges not found by provided IDs");
        }

        TiersSchedule scheduleToSearchWith = mentionedRanges.get(0).getSchedule();
        //find all related to given tier range batch (by validity + country code)
        List<PricingTierRange> allRangesToEdit = tierRangeRepository.findAllByCodesAndValidity(
                byCallingCode.keySet(), scheduleToSearchWith.validFrom(), scheduleToSearchWith.validTo());

        Map<Long, PricingTierRange> pricingTierRangeMap = allRangesToEdit.stream()
                .collect(Collectors.toMap(PricingTierRange::getId, range -> range));

        Set<Country> countries = byCallingCode.keySet().stream()
                .map(Country::new)
                .collect(Collectors.toSet());

        TiersSchedule scheduleFromRequest = pricingTierRangeDtos.get(0).schedule();

        return new ModifyContext(byCallingCode, allRangesToEdit, pricingTierRangeMap,
                countries, scheduleFromRequest, pricingTierRangeDtos);
    }

    private void validateNoOverlapping(ModifyContext context) {
        boolean valid = validateOverlapping(context.countries(), context.scheduleFromRequest().validFrom(),
                context.pricingTierRangeMap().keySet());
        if (!valid) {
            throw new PricingTierRangeException("Price tier ranges overlap");
        }
    }

    private void updateAndSaveRanges(ModifyContext context) {
        List<PricingTierRange> rangesToSave = new ArrayList<>();
        context.pricingTierRangeDtos().forEach(pricingTierRangeDto -> {
            PricingTierRange pricingTierRange;
            if (pricingTierRangeDto.id() != null) {
                pricingTierRange = context.pricingTierRangeMap().get(pricingTierRangeDto.id());
            } else {
                pricingTierRange = createNewTierRange(pricingTierRangeDto);
            }
            updateTierRanges(pricingTierRangeDto, pricingTierRange);
            rangesToSave.add(pricingTierRange);
        });

        List<PricingTierRange> savedRanges = tierRangeRepository.saveAll(rangesToSave);
        cleanupUnusedRanges(context.allRangesToEdit(), savedRanges);
    }

    private static PricingTierRange createNewTierRange(PricingTierRangeDto pricingTierRangeDto) {
        PricingTierRange pricingTierRange;
        pricingTierRange = new PricingTierRange();
        pricingTierRange.setCountry(new Country(pricingTierRangeDto.callingCode()));
        pricingTierRange.setSchedule(new TiersSchedule(pricingTierRangeDto.schedule().validFrom(),
                pricingTierRangeDto.schedule().validTo()));
        pricingTierRange.setName(pricingTierRangeDto.name());
        pricingTierRange.setCategory(pricingTierRangeDto.category());
        pricingTierRange.setTierType(PricingTierRange.TierType.defineTierType(pricingTierRangeDto.lower()));
        return pricingTierRange;
    }

    private void cleanupUnusedRanges(List<PricingTierRange> allRangesToEdit, List<PricingTierRange> savedRanges) {
        Set<Long> allRangesToEditIds = allRangesToEdit.stream()
                .map(PricingTierRange::getId)
                .collect(Collectors.toSet());
        Set<Long> savedRangesIds = savedRanges.stream()
                .map(PricingTierRange::getId)
                .collect(Collectors.toSet());

        allRangesToEditIds.removeAll(savedRangesIds);
        if (!allRangesToEditIds.isEmpty()) {
            tierRangeRepository.deleteByIds(allRangesToEditIds);
        }
    }


    private void updateTierRanges(PricingTierRangeDto pricingTierRangeDto, PricingTierRange pricingTierRange) {
        TierRangeStatus tierRangeStatus =
                PricingTierRangeDto.assigneeTierRangeStatus(
                        pricingTierRange.getSchedule().validFrom(), pricingTierRangeDto.schedule().validTo());
        if (TierRangeStatus.ACTIVE.equals(tierRangeStatus)) {
            pricingTierRange.setSchedule(new TiersSchedule(pricingTierRange.getSchedule().validFrom(),
                    pricingTierRangeDto.schedule().validTo()));
        } else if (TierRangeStatus.FUTURE.equals(tierRangeStatus)) {
            pricingTierRange.setLower(pricingTierRangeDto.lower());
            pricingTierRange.setUpper(pricingTierRangeDto.useUpperMax() ? null : pricingTierRangeDto.upper());
            pricingTierRange.setUseUpperMax(pricingTierRangeDto.useUpperMax());
            TiersSchedule schedule = new TiersSchedule(!getValidFrom(pricingTierRangeDto) ? pricingTierRangeDto.schedule().validFrom()
                    : pricingTierRange.getSchedule().validFrom(), pricingTierRangeDto.schedule().validTo());
            pricingTierRange.setSchedule(schedule);
        }
    }

    private boolean getValidFrom(PricingTierRangeDto pricingTierRangeDto) {
        return pricingTierRangeDto.schedule().validFrom().isBefore(LocalDate.now());
    }

    private boolean validateOverlapping(Set<Country> countries, LocalDate validFrom,
                                        Set<Long> rangesToExclude) {
        List<PricingTierRange> byCallingCodesAndValidity = tierRangeRepository.findAllInterferedByCountriesAndDate(countries, validFrom);
        byCallingCodesAndValidity.removeIf(range -> rangesToExclude.contains(range.getId()));
        return byCallingCodesAndValidity.isEmpty();
    }

    private record ModifyContext(
            Map<Integer, List<PricingTierRangeDto>> byCallingCode,
            List<PricingTierRange> allRangesToEdit,
            Map<Long, PricingTierRange> pricingTierRangeMap,
            Set<Country> countries,
            TiersSchedule scheduleFromRequest,
            List<PricingTierRangeDto> pricingTierRangeDtos
    ) {
    }

}