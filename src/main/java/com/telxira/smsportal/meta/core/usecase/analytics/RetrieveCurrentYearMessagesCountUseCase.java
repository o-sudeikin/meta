package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.core.util.TimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
public class RetrieveCurrentYearMessagesCountUseCase extends RetrieveStatisticsAbstractUseCase {
    private static final ZoneId DEFAULT_TIME_ZONE = ZoneId.of("Europe/Zurich");

    public RetrieveCurrentYearMessagesCountUseCase(MetaAccountRepository metaAccountRepository, PricingAnalyticsService pricingAnalyticsService) {
        super(metaAccountRepository, pricingAnalyticsService);
    }

    public Mono<MonthlyMessagesStatistics> retrieveCurrentYearMessagesStatistics(String businessAccountId, TimeZone timeZone) {
        if (timeZone == null) {
            timeZone = TimeZone.getTimeZone(DEFAULT_TIME_ZONE.getId());
        }

        MetaAccount metaAccount = getMetaAccount(businessAccountId);
        final RetrievePricingAnalyticsQuery query = createQuery(metaAccount, timeZone);
        final ZoneId zoneId = timeZone.toZoneId();
        return pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query)
                .defaultIfEmpty(new PricingAnalytics(Collections.emptyList()))
                .map(pricingAnalytics -> {
                    Map<Month, List<MessageAnalyticsDataPoint>> messagingAnalyticsPerMonth = pricingAnalytics.dataPoints().stream()
                            .collect(groupingBy(dataPoint -> LocalDate.ofInstant(dataPoint.start(), zoneId).getMonth()));

                    return new MonthlyMessagesStatistics(
                            messagingAnalyticsPerMonth.entrySet().stream()
                                    .collect(toMap(Map.Entry::getKey, it -> toGroupedMessageAnalytics(it.getValue())))
                    );
                });
    }

    @Override
    protected RetrievePricingAnalyticsQuery createQuery(MetaAccount metaAccount, TimeZone timeZone) {
        var currentDate = LocalDate.now();
        var currentYearStart = LocalDate.of(currentDate.getYear(), Month.JANUARY, 1);

        return new RetrievePricingAnalyticsQuery(metaAccount.businessAccountId(), AnalyticsGranularity.DAILY,
                TimeUtils.startToInstant(currentYearStart, timeZone),
                TimeUtils.endToInstant(currentDate, timeZone));
    }

}

