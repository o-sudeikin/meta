package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.AnalyticsGranularity;
import com.telxira.smsportal.meta.core.model.GroupedConversationAnalytics;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MonthlyMessagingStatistics;
import com.telxira.smsportal.meta.core.model.RetrieveConversationAnalyticsQuery;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.time.ZoneId.systemDefault;
import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link RetrieveCurrentYearMessagesCountUseCase} instead
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Deprecated(forRemoval = true)
public class RetrieveCurrentYearMessageCountUseCase {

    private final ConversationAnalyticsService conversationAnalyticsService;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<MonthlyMessagingStatistics> retrieveCurrentYearMessagingStatistics(String businessAccountId) {
        MetaAccount metaAccount = getMetaAccount(businessAccountId);
        return conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(createQuery(metaAccount))
                .defaultIfEmpty(new ConversationAnalytics(List.of())) // Obsługa pustych danych
                .map(conversationAnalytics -> {
                    Map<Month, List<ConversationAnalyticsDataPoint>> messagingAnalyticsPerMonth =
                            conversationAnalytics.dataPoints().stream()
                                    .collect(groupingBy(dataPoint ->
                                            LocalDate.ofInstant(dataPoint.start(), ZoneId.systemDefault()).getMonth()));

                    return new MonthlyMessagingStatistics(
                            messagingAnalyticsPerMonth.entrySet().stream()
                                    .collect(toMap(Map.Entry::getKey, it -> toGroupedConversationAnalytics(it.getValue())))
                    );
                });
    }

    private MetaAccount getMetaAccount(String businessAccountId) {
        Optional<MetaAccount> maybeMetaAccount = metaAccountRepository.findByBusinessAccountId(businessAccountId)
                .filter(not(MetaAccount::isDisabled));

        return maybeMetaAccount.orElseGet(() -> {
            log.error("Could not find any meta accounts by business account id [{}]", businessAccountId);
            throw new MetaNotFoundException(MetaAccount.class.toString(), businessAccountId);
        });
    }

    private static RetrieveConversationAnalyticsQuery createQuery(MetaAccount metaAccount) {
        var currentDate = LocalDate.now();
        var currentYearStart = LocalDate.of(currentDate.getYear(), Month.JANUARY, 1);

        return new RetrieveConversationAnalyticsQuery(metaAccount.businessAccountId(), AnalyticsGranularity.DAILY, toInstant(currentYearStart), toInstant(currentDate));
    }

    private static Instant toInstant(LocalDate date) {
        return date.atStartOfDay().toInstant(systemDefault().getRules().getOffset(Instant.now()));
    }

    private static GroupedConversationAnalytics toGroupedConversationAnalytics(List<ConversationAnalyticsDataPoint> dataPoints) {
        var paidConversationCount = dataPoints.stream()
                .filter(not(dataPoint -> dataPoint.conversationType().isFree()))
                .mapToInt(ConversationAnalyticsDataPoint::conversationCount)
                .sum();
        var freeConversationCount = dataPoints.stream()
                .filter(dataPoint -> dataPoint.conversationType().isFree())
                .mapToInt(ConversationAnalyticsDataPoint::conversationCount)
                .sum();

        return new GroupedConversationAnalytics(
                paidConversationCount, freeConversationCount, paidConversationCount + freeConversationCount);
    }
}
