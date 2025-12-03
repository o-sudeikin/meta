package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.DailyPrices;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link DailyPriceProvider} instead
 */
@Deprecated(forRemoval = true)
@Service
@RequiredArgsConstructor
public class DailyPricesProvider {

    private final PricingRepository pricingRepository;

    public Mono<DailyPrices> createDailyPrices(String businessAccountId, LocalDate dateFrom, LocalDate dateTo) {
        return Mono.justOrEmpty(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo))
                .filter(prices -> !prices.isEmpty())
                .map(prices -> {
                    DailyPrices dailyPrices = new DailyPrices(dateFrom, dateTo);
                    prices.forEach(dailyPrices::addPricing);
                    return dailyPrices;
                })
                .defaultIfEmpty(new DailyPrices(dateFrom, dateTo));
    }
}
