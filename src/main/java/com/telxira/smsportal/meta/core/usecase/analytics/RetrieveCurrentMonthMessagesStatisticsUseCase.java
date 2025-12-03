package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.core.util.TimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RetrieveCurrentMonthMessagesStatisticsUseCase extends RetrieveStatisticsAbstractUseCase {
    private static final ZoneId DEFAULT_TIME_ZONE = ZoneId.systemDefault();

    public RetrieveCurrentMonthMessagesStatisticsUseCase(MetaAccountRepository metaAccountRepository, PricingAnalyticsService pricingAnalyticsService) {
        super(metaAccountRepository, pricingAnalyticsService);
    }

    public Mono<DailyMessagesStatistics> retrieveCurrentMonthMessagesStatistics(String businessAccountId, TimeZone timeZone) {
        if(timeZone == null) {
            timeZone = TimeZone.getTimeZone(DEFAULT_TIME_ZONE.getId());
        }

        MetaAccount metaAccount = getMetaAccount(businessAccountId);
        final RetrievePricingAnalyticsQuery query = createQuery(metaAccount, timeZone);
        final ZoneId zoneId = timeZone.toZoneId();
        return pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query)
                .defaultIfEmpty(new PricingAnalytics(Collections.emptyList()))
                .map(pricingAnalytics -> {
                    Map<Integer, List<MessageAnalyticsDataPoint>> analyticsPerDay = pricingAnalytics.dataPoints().stream()
                            .filter(dataPoint -> dataPoint.start().atZone(zoneId).toLocalDate().getMonth() == query.start().atZone(zoneId).toLocalDate().getMonth())
                            .collect(Collectors.groupingBy(dataPoint ->
                                    LocalDate.ofInstant(dataPoint.start(), zoneId).getDayOfMonth()));

                    return new DailyMessagesStatistics(analyticsPerDay.entrySet().stream()
                            .collect(Collectors.toMap(Map.Entry::getKey, it -> toGroupedMessageAnalytics(it.getValue()))));
                });
    }

    @Override
    protected RetrievePricingAnalyticsQuery createQuery(MetaAccount metaAccount, TimeZone timeZone) {
        var currentData = LocalDate.now();
        var currentMonthStart = LocalDate.of(currentData.getYear(), currentData.getMonth(), 1);
        var currentMonthEnd = currentMonthStart.plusMonths(1).minusDays(1);

        return new RetrievePricingAnalyticsQuery(
                metaAccount.businessAccountId(),
                AnalyticsGranularity.DAILY,
                TimeUtils.startToInstant(currentMonthStart, timeZone),
                TimeUtils.endToInstant(currentMonthEnd, timeZone));
    }
}
