package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * Deprecated since Meta introduced new pricing analytics. use {@link RetrieveCurrentMonthMessagesStatisticsUseCase} instead
 */
@Deprecated(forRemoval = true)
@Service
@RequiredArgsConstructor
@Slf4j
public class RetrieveCurrentMonthMessagingStatisticsUseCase {

    private final ConversationAnalyticsService conversationAnalyticsService;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<DailyMessagingStatistics> retrieveCurrentMonthMessagingStatistics(String businessAccountId) {
        MetaAccount metaAccount = getMetaAccount(businessAccountId);
        return conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(createQuery(metaAccount))
                .defaultIfEmpty(new ConversationAnalytics(List.of())) // Obsługa pustych danych
                .map(conversationAnalytics -> {
                    Map<Integer, List<ConversationAnalyticsDataPoint>> messagingAnalyticsPerDay =
                            conversationAnalytics.dataPoints().stream()
                                    .collect(groupingBy(dataPoint ->
                                            LocalDate.ofInstant(dataPoint.start(), ZoneId.systemDefault()).getDayOfMonth()));

                    return new DailyMessagingStatistics(
                            messagingAnalyticsPerDay.entrySet().stream()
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
        var currentMonthStart = LocalDate.of(currentDate.getYear(), currentDate.getMonth(), 1);
        var currentMonthEnd = LocalDate.of(
                currentDate.getYear(), currentDate.getMonth(), 1).plusMonths(1);

        return new RetrieveConversationAnalyticsQuery(metaAccount.businessAccountId(), AnalyticsGranularity.DAILY, toInstant(currentMonthStart), toInstant(currentMonthEnd));
    }

    private static Instant toInstant(LocalDate date) {
        return date.atStartOfDay().toInstant(ZoneId.systemDefault().getRules().getOffset(Instant.now()));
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
