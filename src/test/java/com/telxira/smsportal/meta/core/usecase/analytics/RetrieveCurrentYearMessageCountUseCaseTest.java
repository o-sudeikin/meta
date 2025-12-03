package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.ConversationType;
import com.telxira.smsportal.meta.core.model.GroupedConversationAnalytics;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MonthlyMessagingStatistics;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.time.ZoneOffset.UTC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RetrieveCurrentYearMessageCountUseCaseTest {

    private final ConversationAnalyticsService conversationAnalyticsService = mock(ConversationAnalyticsService.class);
    private final MetaAccountRepository metaAccountRepository = mock(MetaAccountRepository.class);
    private final RetrieveCurrentYearMessageCountUseCase retrieveCurrentYearMessageCountUseCase =
            new RetrieveCurrentYearMessageCountUseCase(conversationAnalyticsService, metaAccountRepository);

    @Test
    void shouldRetrieveCurrentYearMonthlyMessagingStatistics() {
        // given
        var businessAccountId = "c4ut10n3d";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(new MetaAccount()));
        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of(
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 1, 1)),
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                11,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                toStartDayInstant(LocalDate.of(2022, 3, 1)),
                                123,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 1, 1)),
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                33,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                toStartDayInstant(LocalDate.of(2022, 3, 1)),
                                876,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 1, 1)),
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                66,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                toStartDayInstant(LocalDate.of(2022, 3, 1)),
                                0,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE")))));

        // when
        MonthlyMessagingStatistics monthlyMessagingStatistics = retrieveCurrentYearMessageCountUseCase
                .retrieveCurrentYearMessagingStatistics(businessAccountId).block();

        // then
        assertThat(monthlyMessagingStatistics)
                .usingRecursiveComparison()
                .isEqualTo(new MonthlyMessagingStatistics(
                        Map.of(
                                Month.JANUARY, new GroupedConversationAnalytics(11, 99, 110),
                                Month.FEBRUARY, new GroupedConversationAnalytics(123, 876, 999))));
    }

    @Test
    void shouldRetrieveCurrentYearMonthlyMessagingStatisticsWithPartialSourceData() {
        // given
        var businessAccountId = "Un4bd00ct5";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(new MetaAccount()));
        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of(
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 1, 1)),
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                33,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                toStartDayInstant(LocalDate.of(2022, 3, 1)),
                                12,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 2, 1)),
                                toStartDayInstant(LocalDate.of(2022, 3, 1)),
                                32,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE")))));

        // when
        MonthlyMessagingStatistics monthlyMessagingStatistics = retrieveCurrentYearMessageCountUseCase
                .retrieveCurrentYearMessagingStatistics(businessAccountId).block();

        // then
        assertThat(monthlyMessagingStatistics)
                .usingRecursiveComparison()
                .isEqualTo(new MonthlyMessagingStatistics(
                        Map.of(
                                Month.JANUARY, new GroupedConversationAnalytics(33, 0, 33),
                                Month.FEBRUARY, new GroupedConversationAnalytics(0, 44, 44))));
    }

    private static Instant toStartDayInstant(LocalDate date) {
        return Instant.from(date.atStartOfDay().atOffset(UTC));
    }

    @Test
    void shouldFailToRetrieveCurrentYearMonthlyMessagingStatisticsWhenMetaAccountAbsent() {
        // given
        var businessAccountId = "nonexistent";
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.empty());

        // when-then
        assertThatThrownBy(() -> retrieveCurrentYearMessageCountUseCase.retrieveCurrentYearMessagingStatistics(businessAccountId))
                .isInstanceOf(MetaNotFoundException.class);
    }
}