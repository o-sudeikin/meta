package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.GroupedMessageAnalytics;
import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.RetrievePricingAnalyticsQuery;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import static java.util.function.Predicate.not;

@Slf4j
@RequiredArgsConstructor
public abstract class RetrieveStatisticsAbstractUseCase {
    protected final MetaAccountRepository metaAccountRepository;
    protected final PricingAnalyticsService pricingAnalyticsService;

    protected abstract RetrievePricingAnalyticsQuery createQuery(MetaAccount metaAccount, TimeZone timeZone);

    protected MetaAccount getMetaAccount(String businessAccountId) {
        Optional<MetaAccount> maybeMetaAccount = metaAccountRepository.findByBusinessAccountId(businessAccountId)
                .filter(not(MetaAccount::isDisabled));

        return maybeMetaAccount.orElseGet(() -> {
            log.error("Could not find any meta accounts by business account id [{}]", businessAccountId);
            throw new MetaNotFoundException(MetaAccount.class.toString(), businessAccountId);
        });
    }

    protected static GroupedMessageAnalytics toGroupedMessageAnalytics(List<MessageAnalyticsDataPoint> dataPoints) {
        var paidMessagesCount = dataPoints.stream()
                .filter(dataPoint -> !dataPoint.pricingType().isFree())
                .mapToLong(MessageAnalyticsDataPoint::volume)
                .sum();
        var freeMessagesCount = dataPoints.stream()
                .filter(dataPoint -> dataPoint.pricingType().isFree())
                .mapToLong(MessageAnalyticsDataPoint::volume)
                .sum();

        return new GroupedMessageAnalytics(paidMessagesCount, freeMessagesCount, paidMessagesCount + freeMessagesCount);
    }
}
