package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.DailyPrice;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DailyPriceProvider {

    private final PricingRepository pricingRepository;

    public Mono<DailyPrice> createDailyPrices(String businessAccountId, LocalDate dateFrom, LocalDate dateTo) {
        return Mono.justOrEmpty(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo))
                .filter(prices -> !prices.isEmpty())
                .map(prices -> {
                    DailyPrice dailyPrices = new DailyPrice(dateFrom, dateTo);
                    prices.forEach(dailyPrices::addPricing);
                    return dailyPrices;
                })
                .defaultIfEmpty(new DailyPrice(dateFrom, dateTo));
    }
}
