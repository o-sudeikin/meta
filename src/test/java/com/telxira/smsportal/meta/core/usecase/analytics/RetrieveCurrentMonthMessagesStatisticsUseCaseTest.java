
package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import com.telxira.smsportal.pricing.core.model.MessageCategory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetrieveCurrentMonthMessagesStatisticsUseCaseTest {
    private static final TimeZone timeZone = TimeZone.getTimeZone(ZoneId.systemDefault());

    private MetaAccountRepository metaAccountRepository;
    private PricingAnalyticsService pricingAnalyticsService;

    private RetrieveCurrentMonthMessagesStatisticsUseCase useCase;

    private String businessAccountId;
    private MetaAccount metaAccount;

    @BeforeEach
    void setUp() {
        metaAccountRepository = Mockito.mock(MetaAccountRepository.class);
        pricingAnalyticsService = Mockito.mock(PricingAnalyticsService.class);

        useCase = new RetrieveCurrentMonthMessagesStatisticsUseCase(metaAccountRepository, pricingAnalyticsService);
        businessAccountId = "business-account-123";
        metaAccount = MetaAccount.builder()
                .id(1L)
                .externalId(UUID.randomUUID())
                .businessAccountId(businessAccountId)
                .accessToken("test-access-token")
                .isDisabled(false)
                .build();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldReturnStatistics_whenAccountFoundAndServiceReturnsData() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(1), PricingType.REGULAR, 100L),
                createDataPoint(currentDate.withDayOfMonth(1), PricingType.FREE_CUSTOMER_SERVICE, 50L),
                createDataPoint(currentDate.withDayOfMonth(15), PricingType.REGULAR, 200L),
                createDataPoint(currentDate.withDayOfMonth(15), PricingType.FREE_ENTRY_POINT, 75L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(2);
                    assertThat(statistics.messagesStatistics().get(1))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 50L, 150L));
                    assertThat(statistics.messagesStatistics().get(15))
                            .isEqualTo(new GroupedMessageAnalytics(200L, 75L, 275L));
                    return true;
                })
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(argThat(query ->
                query.businessAccountId().equals(businessAccountId) &&
                        query.granularity() == AnalyticsGranularity.DAILY));
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldReturnEmptyStatistics_whenServiceReturnsEmptyData() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).isEmpty();
                    return true;
                })
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class));
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldThrowException_whenAccountNotFound() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(MetaNotFoundException.class, () -> {
            useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone);
        });

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldThrowException_whenAccountIsDisabled() {
        // Given
        MetaAccount disabledAccount = MetaAccount.builder()
                .id(1L)
                .externalId(UUID.randomUUID())
                .businessAccountId(businessAccountId)
                .accessToken("test-access-token")
                .isDisabled(true)
                .build();

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(disabledAccount));

        // When & Then
        Assertions.assertThrows(MetaNotFoundException.class, () -> {
            StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone));
        });

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleMultipleDataPointsPerDay() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(5), PricingType.REGULAR, 50L),
                createDataPoint(currentDate.withDayOfMonth(5), PricingType.REGULAR, 100L),
                createDataPoint(currentDate.withDayOfMonth(5), PricingType.FREE_CUSTOMER_SERVICE, 30L),
                createDataPoint(currentDate.withDayOfMonth(5), PricingType.FREE_ENTRY_POINT, 20L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(1);
                    GroupedMessageAnalytics dayStats = statistics.messagesStatistics().get(5);
                    assertThat(dayStats.paidMessageCount()).isEqualTo(150L); // 50 + 100
                    assertThat(dayStats.freeMessageCount()).isEqualTo(50L);  // 30 + 20
                    assertThat(dayStats.messageCount()).isEqualTo(200L);     // 150 + 50
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleOnlyPaidMessages() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(10), PricingType.REGULAR, 100L),
                createDataPoint(currentDate.withDayOfMonth(20), PricingType.REGULAR, 200L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(2);
                    assertThat(statistics.messagesStatistics().get(10))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 0L, 100L));
                    assertThat(statistics.messagesStatistics().get(20))
                            .isEqualTo(new GroupedMessageAnalytics(200L, 0L, 200L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleOnlyFreeMessages() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(3), PricingType.FREE_CUSTOMER_SERVICE, 150L),
                createDataPoint(currentDate.withDayOfMonth(25), PricingType.FREE_ENTRY_POINT, 100L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(2);
                    assertThat(statistics.messagesStatistics().get(3))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 150L, 150L));
                    assertThat(statistics.messagesStatistics().get(25))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 100L, 100L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleZeroVolumeMessages() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(7), PricingType.REGULAR, 0L),
                createDataPoint(currentDate.withDayOfMonth(7), PricingType.FREE_CUSTOMER_SERVICE, 0L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(1);
                    assertThat(statistics.messagesStatistics().get(7))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 0L, 0L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldVerifyQueryParametersForCurrentMonth() {
        // Given
        LocalDate now = LocalDate.now();
        LocalDate expectedStart = LocalDate.of(now.getYear(), now.getMonth(), 1);
        LocalDate expectedEnd = expectedStart.plusMonths(1).minusDays(1);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(new PricingAnalytics(Collections.emptyList())));

        // When
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextCount(1)
                .verifyComplete();

        // Then
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(argThat(query -> {
            assertThat(query.businessAccountId()).isEqualTo(businessAccountId);
            assertThat(query.granularity()).isEqualTo(AnalyticsGranularity.DAILY);

            // Verify start time is beginning of current month
            LocalDate actualStart = LocalDate.ofInstant(query.start(), timeZone.toZoneId());
            assertThat(actualStart).isEqualTo(expectedStart);

            // Verify end time is beginning of next month
            LocalDate actualEnd = LocalDate.ofInstant(query.end(), timeZone.toZoneId());
            assertThat(actualEnd).isEqualTo(expectedEnd);

            return true;
        }));
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldPropagateServiceError() {
        // Given
        RuntimeException serviceException = new RuntimeException("Service unavailable");

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.error(serviceException));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectError(RuntimeException.class)
                .verify();

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class));
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleDataPointsFromDifferentMonths() {
        // Given - Mix of current month and other month data (edge case)
        LocalDate currentDate = LocalDate.now();
        LocalDate previousMonth = currentDate.minusMonths(1);

        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(2), PricingType.REGULAR, 100L),
                // This shouldn't happen in practice, but test robustness
                createDataPoint(previousMonth.withDayOfMonth(15), PricingType.REGULAR, 200L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    //it should contain data from current month ONLY excluding previous month
                    assertThat(statistics.messagesStatistics()).hasSize(1);
                    assertThat(statistics.messagesStatistics().get(2))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 0L, 100L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentMonthMessagesStatistics_shouldHandleLargeVolumeData() {
        // Given
        LocalDate currentDate = LocalDate.now();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(currentDate.withDayOfMonth(1), PricingType.REGULAR, 1000000L),
                createDataPoint(currentDate.withDayOfMonth(1), PricingType.FREE_CUSTOMER_SERVICE, 500000L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagesStatistics()).hasSize(1);
                    assertThat(statistics.messagesStatistics().get(1))
                            .isEqualTo(new GroupedMessageAnalytics(1000000L, 500000L, 1500000L));
                    return true;
                })
                .verifyComplete();
    }

    private MessageAnalyticsDataPoint createDataPoint(LocalDate date, PricingType pricingType, Long volume) {
        Instant startInstant = date.atStartOfDay(ZoneId.systemDefault()).toInstant();
        return new MessageAnalyticsDataPoint(
                startInstant,
                startInstant.plus(1, ChronoUnit.HOURS),
                "+1234567890",
                "US",
                "0:10000",
                pricingType,
                MessageCategory.AUTHENTICATION,
                volume,
                BigDecimal.valueOf(0.1)
        );
    }
}