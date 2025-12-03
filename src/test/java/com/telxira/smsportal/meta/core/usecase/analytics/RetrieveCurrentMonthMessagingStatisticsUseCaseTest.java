package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.ConversationType;
import com.telxira.smsportal.meta.core.model.DailyMessagingStatistics;
import com.telxira.smsportal.meta.core.model.GroupedConversationAnalytics;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.time.ZoneOffset.UTC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RetrieveCurrentMonthMessagingStatisticsUseCaseTest {

    private final ConversationAnalyticsService conversationAnalyticsService = mock(ConversationAnalyticsService.class);
    private final MetaAccountRepository metaAccountRepository = mock(MetaAccountRepository.class);
    private final RetrieveCurrentMonthMessagingStatisticsUseCase retrieveCurrentMonthMessagingStatisticsUseCase =
            new RetrieveCurrentMonthMessagingStatisticsUseCase(conversationAnalyticsService, metaAccountRepository);

    @Test
    void shouldRetrieveCurrentMonthMessagingStatistics() {
        // given
        var businessAccountId = "b1nd0051d35";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(new MetaAccount()));
        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of(
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                11,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                toStartDayInstant(LocalDate.of(2022, 12, 3)),
                                123,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                33,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                toStartDayInstant(LocalDate.of(2022, 12, 3)),
                                876,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                66,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                toStartDayInstant(LocalDate.of(2022, 12, 3)),
                                0,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE")))));

        // when
        DailyMessagingStatistics dailyMessagingStatistics = retrieveCurrentMonthMessagingStatisticsUseCase
                .retrieveCurrentMonthMessagingStatistics(businessAccountId).block();

        // then
        assertThat(dailyMessagingStatistics)
                .usingRecursiveComparison()
                .isEqualTo(new DailyMessagingStatistics(
                        Map.of(
                                1, new GroupedConversationAnalytics(11, 99, 110),
                                2, new GroupedConversationAnalytics(123, 876, 999))));
    }

    @Test
    void shouldRetrieveCurrentMonthMessagingStatisticsWithPartialSourceData() {
        // given
        var businessAccountId = "0bf05c4t35";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(new MetaAccount()));
        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of(
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                88,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                toStartDayInstant(LocalDate.of(2022, 12, 3)),
                                45,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                toStartDayInstant(LocalDate.of(2022, 12, 3)),
                                54,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE")))));

        // when
        DailyMessagingStatistics dailyMessagingStatistics = retrieveCurrentMonthMessagingStatisticsUseCase
                .retrieveCurrentMonthMessagingStatistics(businessAccountId).block();

        // then
        assertThat(dailyMessagingStatistics)
                .usingRecursiveComparison()
                .isEqualTo(new DailyMessagingStatistics(
                        Map.of(
                                1, new GroupedConversationAnalytics(88, 0, 88),
                                2, new GroupedConversationAnalytics(0, 99, 99))));
    }

    private static Instant toStartDayInstant(LocalDate date) {
        return Instant.from(date.atStartOfDay().atOffset(UTC));
    }

    @Test
    void shouldFailToRetrieveCurrentMonthMessagingStatisticsWhenMetaAccountAbsent() {
        // given
        var businessAccountId = "nonexistent";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.empty());

        // when-then
        assertThatThrownBy(() -> retrieveCurrentMonthMessagingStatisticsUseCase.retrieveCurrentMonthMessagingStatistics(businessAccountId))
                .isInstanceOf(MetaNotFoundException.class);
    }
}