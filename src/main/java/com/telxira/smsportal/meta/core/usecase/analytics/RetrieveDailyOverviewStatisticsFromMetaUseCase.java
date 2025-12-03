package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.AnalyticsGranularity;
import com.telxira.smsportal.meta.core.model.balance.ConversationDataStatistics;
import com.telxira.smsportal.meta.core.model.RetrieveConversationAnalyticsQuery;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.DailyPrices;
import com.telxira.smsportal.pricing.core.model.SimpleDataPointWithCost;
import com.telxira.smsportal.pricing.core.service.MetaStatisticPricingService;
import com.telxira.smsportal.pricing.core.usecase.DailyPricesProvider;
import com.telxira.smsportal.pricing.core.usecase.FindAllDialCodesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link RetrieveDailyStatisticsFromMetaUseCase} instead
 */
@Deprecated(forRemoval = true)
@Service
@RequiredArgsConstructor
public class RetrieveDailyOverviewStatisticsFromMetaUseCase {

    private final ConversationAnalyticsService conversationAnalyticsService;
    private final DailyPricesProvider dailyPricesProvider;
    private final MetaStatisticPricingService metaStatisticPricingService;
    private final FindAllDialCodesUseCase findAllDialCodesUseCase;

    public Mono<ConversationDataStatistics> retrieveDailyOverviewStatisticsWithCostFromMeta(StatisticsCountFilters filters, String businessAccountId) {
        extendPeriodDueToStatsRetrievalIssue(filters);//walk around to be able to show stats for one day.

        RetrieveConversationAnalyticsQuery query = createQueryWithStartDateOneDayBefore(businessAccountId, filters);

        Mono<ConversationAnalytics> conversationAnalyticsMono = conversationAnalyticsService
                .retrieveConversationAnalyticsForPeriod(query)
                .switchIfEmpty(Mono.error(new RuntimeException("conversationAnalyticsMono is empty!")));

        Mono<DailyPrices> dailyPrices = dailyPricesProvider
                .createDailyPrices(businessAccountId, filters.getFrom(), filters.getTo())
                .switchIfEmpty(Mono.error(new RuntimeException("dailyPrices is empty!")));

        Mono<Map<String, DialCodeDto>> allMapByCodeMono = findAllDialCodesUseCase
                .findAllMapByCode()
                .switchIfEmpty(Mono.error(new RuntimeException("allMapByCodeMono is empty!")));

        return Mono.zip(conversationAnalyticsMono, dailyPrices, allMapByCodeMono)
                .map(tuple -> {
                    List<SimpleDataPointWithCost> simpleDataWithPriceList = metaStatisticPricingService.merge(tuple.getT1().dataPoints(), Optional.of(tuple.getT2()), tuple.getT3());
                    return metaStatisticPricingService.mapDailyStatistics(simpleDataWithPriceList, query.start(), query.end());
                });
    }

    private static void extendPeriodDueToStatsRetrievalIssue(StatisticsCountFilters filters) {
        int stableSystemsDaysCount = 2;
        filters.setFrom(filters.getFrom().minusDays(stableSystemsDaysCount));
    }

    private RetrieveConversationAnalyticsQuery createQueryWithStartDateOneDayBefore(String businessAccountId, StatisticsCountFilters filters) {
        return new RetrieveConversationAnalyticsQuery(
                businessAccountId,
                AnalyticsGranularity.DAILY,
                filters.getInstanceFrom().minus(1, ChronoUnit.DAYS),
                filters.getInstanceTo());
    }
}