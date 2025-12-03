package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.balance.MessageDataStatistics;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.core.util.TimeUtils;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.DailyPrice;
import com.telxira.smsportal.pricing.core.model.MessageDailyPricedDataPoint;
import com.telxira.smsportal.pricing.core.usecase.MergeAndMapStatisticUseCase;
import com.telxira.smsportal.pricing.core.usecase.DailyPriceProvider;
import com.telxira.smsportal.pricing.core.usecase.FindAllDialCodesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;

@Service
@RequiredArgsConstructor
public class RetrieveDailyStatisticsFromMetaUseCase {
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Europe/Zurich");

    private final PricingAnalyticsService pricingAnalyticsService;
    private final DailyPriceProvider dailyPriceProvider;
    private final FindAllDialCodesUseCase findAllDialCodesUseCase;
    private final MergeAndMapStatisticUseCase mergeUseCase;

    public Mono<MessageDataStatistics> retrieveDailyStatisticsWithCostFromMeta(StatisticsCountFilters filters, String businessAccountId, TimeZone timeZone) {
        if(timeZone == null) {
            timeZone = TimeZone.getTimeZone(DEFAULT_ZONE);
        }

        RetrievePricingAnalyticsQuery query = createQuery(businessAccountId, filters, timeZone);

        Mono<PricingAnalytics> pricingAnalyticsMono = pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query);

        Mono<DailyPrice> dailyPriceMono = dailyPriceProvider.createDailyPrices(
                businessAccountId,
                query.start().atZone(timeZone.toZoneId()).toLocalDate(),
                query.end().atZone(timeZone.toZoneId()).toLocalDate());

        Mono<Map<String, DialCodeDto>> allMapByCodeMono = findAllDialCodesUseCase.findAllMapByCode();

        final ZoneId zoneId = timeZone.toZoneId();
        return Mono.zip(pricingAnalyticsMono, dailyPriceMono, allMapByCodeMono)
                .map(tulpe -> {
                    List<MessageAnalyticsDataPoint> metaDataPoints = tulpe.getT1().dataPoints();
                    Optional<DailyPrice> dailyPriceOpt = Optional.of(tulpe.getT2());
                    Map<String, DialCodeDto> dialCodeMap = tulpe.getT3();
                    List<MessageDailyPricedDataPoint> dailyPriceDataPoints = mergeUseCase.merge(metaDataPoints, dailyPriceOpt, dialCodeMap, zoneId);
                    return mergeUseCase.mapDailyStatistics(dailyPriceDataPoints, query.start(), query.end(), zoneId);
                });
    }

    private RetrievePricingAnalyticsQuery createQuery(String businessAccountId, StatisticsCountFilters filters,
                                                      TimeZone timeZone) {
        return new RetrievePricingAnalyticsQuery(
                businessAccountId,
                AnalyticsGranularity.DAILY,
                TimeUtils.startToInstant(filters.getFrom(), timeZone),
                TimeUtils.endToInstant(filters.getTo(), timeZone)
        );
    }
}