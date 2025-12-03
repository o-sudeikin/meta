package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class DeleteTierRangeUseCase {

    private final PricingTierRangeRepository tierRangeRepository;
    private final PricingRepository pricingRepository;

    @Transactional
    public Mono<Void> delete(Long id) {
        PricingTierRange pricingTierRange = getFuturePricingTierRange(id);
        if (pricingTierRange != null) {
            List<Pricing> bindPrices = pricingRepository.findByTierRanges(Set.of(pricingTierRange.getId()));
            if(!bindPrices.isEmpty()) {
                Set<Long> ids = bindPrices.stream().map(Pricing::getId).collect(Collectors.toSet());
                return Mono.error(new PricingTierRangeException("Can't remove Pricing Tier Range because there are pricing bind to it. Pricing ids: "
                        + ids));
            }
            tierRangeRepository.delete(pricingTierRange.getId());
        }
        return Mono.empty();
    }

    private PricingTierRange getFuturePricingTierRange(Long id) {
        return tierRangeRepository.findByIdAndFuture(id).orElseThrow(() -> new PricingTierRangeException(id.toString()));
    }

    @Transactional
    public Mono<Void> deleteBatch(Set<Integer> callingCodes, LocalDate validFrom, LocalDate validTo) {
        if (callingCodes == null || callingCodes.isEmpty() || validFrom == null) {
            return Mono.error(new PricingTierRangeException("To delete tier ranges you have provide calling codes and validity range in future"));
        }

        Set<Long> rangeIds = tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo).stream()
                .filter(range -> range.getSchedule().validFrom().isAfter(LocalDate.now()))
                .map(PricingTierRange::getId).collect(Collectors.toSet());

        List<Pricing> bindPrices = pricingRepository.findByTierRanges(new HashSet<>(rangeIds));
        if(!bindPrices.isEmpty()) {
            Set<Long> ids = bindPrices.stream().map(Pricing::getId).collect(Collectors.toSet());
            return Mono.error(new PricingTierRangeException("Can't remove Pricing Tier Range because there are pricing bind to it. Pricing ids: "
                    + ids));
        }

        tierRangeRepository.deleteByIds(rangeIds);
        return Mono.empty();
    }

}
