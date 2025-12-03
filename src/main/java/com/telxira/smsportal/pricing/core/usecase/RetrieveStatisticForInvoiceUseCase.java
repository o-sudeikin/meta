package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.core.util.TimeUtils;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.DailyPrice;
import com.telxira.smsportal.pricing.core.model.invoice.AnalyticsForInvoice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetrieveStatisticForInvoiceUseCase {
    private static final java.time.ZoneId ZONE = ZoneId.of("Europe/Zurich");

    private final PricingAnalyticsService pricingAnalyticsService;
    private final DailyPriceProvider dailyPriceProvider;
    private final FindAllDialCodesUseCase findAllDialCodesUseCase;
    private final MergeAndMapStatisticUseCase mergeUseCase;

    public Mono<List<AnalyticsForInvoice>> retrieveStatisticForInvoice(MetaAccount metaAccount, LocalDate from, LocalDate to) {
        final RetrievePricingAnalyticsQuery query = createQuery(metaAccount, from, to, TimeZone.getTimeZone(ZONE));
        Mono<PricingAnalytics> statisticFromMeta = pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query);
        Mono<DailyPrice> dailyPriceMono = dailyPriceProvider.createDailyPrices(metaAccount.businessAccountId(), query.start().atZone(ZONE).toLocalDate(),
                query.end().atZone(ZONE).toLocalDate());

        Mono<Map<String, DialCodeDto>> allMapByCodeMono = findAllDialCodesUseCase.findAllMapByCode();
        return Mono.zip(statisticFromMeta, dailyPriceMono, allMapByCodeMono)
                .map(tulpe -> {
                    List<MessageAnalyticsDataPoint> metaDataPoints = tulpe.getT1().dataPoints();
                    Map<String, List<MessageAnalyticsDataPoint>> byPhoneNumbers = metaDataPoints.stream()
                            .collect(Collectors.groupingBy(MessageAnalyticsDataPoint::phoneNumber));
                    Optional<DailyPrice> dailyPriceOpt = Optional.of(tulpe.getT2());
                    Map<String, DialCodeDto> dialCodeMap = tulpe.getT3();

                    return byPhoneNumbers.entrySet().stream()
                            .map(phoneDataPointsEntry -> new AnalyticsForInvoice(phoneDataPointsEntry.getKey(),
                                    mergeUseCase.merge(phoneDataPointsEntry.getValue(), dailyPriceOpt, dialCodeMap, ZONE)))
                            .toList();
                });
    }

    private static RetrievePricingAnalyticsQuery createQuery(MetaAccount metaAccount, LocalDate from, LocalDate to,
                                                             TimeZone timeZone) {
        return new RetrievePricingAnalyticsQuery(
                metaAccount.businessAccountId(),
                AnalyticsGranularity.DAILY,
                TimeUtils.startToInstant(from, timeZone),
                TimeUtils.endToInstant(to, timeZone));
    }
}
