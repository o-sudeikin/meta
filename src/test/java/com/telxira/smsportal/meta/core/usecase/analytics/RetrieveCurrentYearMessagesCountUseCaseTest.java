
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
import java.time.Month;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetrieveCurrentYearMessagesCountUseCaseTest {

    private MetaAccountRepository metaAccountRepository;
    private PricingAnalyticsService pricingAnalyticsService;

    private RetrieveCurrentYearMessagesCountUseCase useCase;

    private String businessAccountId;
    private MetaAccount metaAccount;

    private static final TimeZone TIME_ZONE = TimeZone.getTimeZone("Europe/Warsaw");

    @BeforeEach
    void setUp() {
        metaAccountRepository = Mockito.mock(MetaAccountRepository.class);
        pricingAnalyticsService = Mockito.mock(PricingAnalyticsService.class);

        useCase = new RetrieveCurrentYearMessagesCountUseCase(metaAccountRepository, pricingAnalyticsService);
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
    void retrieveCurrentYearMessagesStatistics_shouldReturnStatistics_whenAccountFoundAndServiceReturnsData() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.JANUARY, 15), PricingType.REGULAR, 100L),
                createDataPoint(LocalDate.of(currentYear, Month.JANUARY, 20), PricingType.FREE_CUSTOMER_SERVICE, 50L),
                createDataPoint(LocalDate.of(currentYear, Month.MARCH, 10), PricingType.REGULAR, 200L),
                createDataPoint(LocalDate.of(currentYear, Month.MARCH, 25), PricingType.FREE_ENTRY_POINT, 75L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(2);
                    assertThat(statistics.messagingStatistics().get(Month.JANUARY))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 50L, 150L));
                    assertThat(statistics.messagingStatistics().get(Month.MARCH))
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
    void retrieveCurrentYearMessagesStatistics_shouldReturnEmptyStatistics_whenServiceReturnsEmptyData() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).isEmpty();
                    return true;
                })
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class));
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldThrowException_whenAccountNotFound() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(MetaNotFoundException.class, () -> {
            useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE);
        });

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldThrowException_whenAccountIsDisabled() {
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
            useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE);
        });

        verify(metaAccountRepository).findByBusinessAccountId(businessAccountId);
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleMultipleDataPointsPerMonth() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.FEBRUARY, 5), PricingType.REGULAR, 50L),
                createDataPoint(LocalDate.of(currentYear, Month.FEBRUARY, 15), PricingType.REGULAR, 100L),
                createDataPoint(LocalDate.of(currentYear, Month.FEBRUARY, 8), PricingType.FREE_CUSTOMER_SERVICE, 30L),
                createDataPoint(LocalDate.of(currentYear, Month.FEBRUARY, 20), PricingType.FREE_ENTRY_POINT, 20L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(1);
                    GroupedMessageAnalytics februaryStats = statistics.messagingStatistics().get(Month.FEBRUARY);
                    assertThat(februaryStats.paidMessageCount()).isEqualTo(150L); // 50 + 100
                    assertThat(februaryStats.freeMessageCount()).isEqualTo(50L);  // 30 + 20
                    assertThat(februaryStats.messageCount()).isEqualTo(200L);     // 150 + 50
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleAllMonthsOfYear() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.JANUARY, 1), PricingType.REGULAR, 10L),
                createDataPoint(LocalDate.of(currentYear, Month.FEBRUARY, 1), PricingType.REGULAR, 20L),
                createDataPoint(LocalDate.of(currentYear, Month.MARCH, 1), PricingType.REGULAR, 30L),
                createDataPoint(LocalDate.of(currentYear, Month.APRIL, 1), PricingType.REGULAR, 40L),
                createDataPoint(LocalDate.of(currentYear, Month.MAY, 1), PricingType.REGULAR, 50L),
                createDataPoint(LocalDate.of(currentYear, Month.JUNE, 1), PricingType.REGULAR, 60L),
                createDataPoint(LocalDate.of(currentYear, Month.JULY, 1), PricingType.REGULAR, 70L),
                createDataPoint(LocalDate.of(currentYear, Month.AUGUST, 1), PricingType.REGULAR, 80L),
                createDataPoint(LocalDate.of(currentYear, Month.SEPTEMBER, 1), PricingType.REGULAR, 90L),
                createDataPoint(LocalDate.of(currentYear, Month.OCTOBER, 1), PricingType.REGULAR, 100L),
                createDataPoint(LocalDate.of(currentYear, Month.NOVEMBER, 1), PricingType.REGULAR, 110L),
                createDataPoint(LocalDate.of(currentYear, Month.DECEMBER, 1), PricingType.REGULAR, 120L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(12);
                    assertThat(statistics.messagingStatistics().get(Month.JANUARY))
                            .isEqualTo(new GroupedMessageAnalytics(10L, 0L, 10L));
                    assertThat(statistics.messagingStatistics().get(Month.DECEMBER))
                            .isEqualTo(new GroupedMessageAnalytics(120L, 0L, 120L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleOnlyPaidMessages() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.APRIL, 10), PricingType.REGULAR, 100L),
                createDataPoint(LocalDate.of(currentYear, Month.JULY, 20), PricingType.REGULAR, 200L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(2);
                    assertThat(statistics.messagingStatistics().get(Month.APRIL))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 0L, 100L));
                    assertThat(statistics.messagingStatistics().get(Month.JULY))
                            .isEqualTo(new GroupedMessageAnalytics(200L, 0L, 200L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleOnlyFreeMessages() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.MAY, 3), PricingType.FREE_CUSTOMER_SERVICE, 150L),
                createDataPoint(LocalDate.of(currentYear, Month.SEPTEMBER, 25), PricingType.FREE_ENTRY_POINT, 100L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(2);
                    assertThat(statistics.messagingStatistics().get(Month.MAY))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 150L, 150L));
                    assertThat(statistics.messagingStatistics().get(Month.SEPTEMBER))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 100L, 100L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleZeroVolumeMessages() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.JUNE, 7), PricingType.REGULAR, 0L),
                createDataPoint(LocalDate.of(currentYear, Month.JUNE, 15), PricingType.FREE_CUSTOMER_SERVICE, 0L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(1);
                    assertThat(statistics.messagingStatistics().get(Month.JUNE))
                            .isEqualTo(new GroupedMessageAnalytics(0L, 0L, 0L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleDataPointsFromDifferentYears() {
        // Given - Mix of current year and other year data (edge case that shouldn't happen in practice)
        int currentYear = LocalDate.now().getYear();
        int previousYear = currentYear - 1;

        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.JANUARY, 1), PricingType.REGULAR, 100L),
                // This shouldn't happen in practice, but test robustness
                createDataPoint(LocalDate.of(previousYear, Month.DECEMBER, 31), PricingType.REGULAR, 200L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    // Should have entries for both January (current year) and December (previous year)
                    assertThat(statistics.messagingStatistics()).hasSize(2);
                    assertThat(statistics.messagingStatistics().get(Month.JANUARY))
                            .isEqualTo(new GroupedMessageAnalytics(100L, 0L, 100L));
                    assertThat(statistics.messagingStatistics().get(Month.DECEMBER))
                            .isEqualTo(new GroupedMessageAnalytics(200L, 0L, 200L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleLargeVolumeData() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.AUGUST, 1), PricingType.REGULAR, 1000000L),
                createDataPoint(LocalDate.of(currentYear, Month.AUGUST, 15), PricingType.FREE_CUSTOMER_SERVICE, 500000L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(1);
                    assertThat(statistics.messagingStatistics().get(Month.AUGUST))
                            .isEqualTo(new GroupedMessageAnalytics(1000000L, 500000L, 1500000L));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void retrieveCurrentYearMessagesStatistics_shouldHandleMixedPricingTypesPerMonth() {
        // Given
        int currentYear = LocalDate.now().getYear();
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(LocalDate.of(currentYear, Month.OCTOBER, 5), PricingType.REGULAR, 50L),
                createDataPoint(LocalDate.of(currentYear, Month.OCTOBER, 10), PricingType.FREE_CUSTOMER_SERVICE, 30L),
                createDataPoint(LocalDate.of(currentYear, Month.OCTOBER, 15), PricingType.FREE_ENTRY_POINT, 20L),
                createDataPoint(LocalDate.of(currentYear, Month.OCTOBER, 20), PricingType.REGULAR, 100L)
        );
        PricingAnalytics pricingAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));
        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(pricingAnalytics));

        // When & Then
        StepVerifier.create(useCase.retrieveCurrentYearMessagesStatistics(businessAccountId, TIME_ZONE))
                .expectNextMatches(statistics -> {
                    assertThat(statistics.messagingStatistics()).hasSize(1);
                    GroupedMessageAnalytics octoberStats = statistics.messagingStatistics().get(Month.OCTOBER);
                    assertThat(octoberStats.paidMessageCount()).isEqualTo(150L); // 50 + 100
                    assertThat(octoberStats.freeMessageCount()).isEqualTo(50L);  // 30 + 20
                    assertThat(octoberStats.messageCount()).isEqualTo(200L);     // 150 + 50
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
                "0:100000",
                pricingType,
                MessageCategory.AUTHENTICATION,
                volume,
                BigDecimal.valueOf(0.1)
        );
    }
}