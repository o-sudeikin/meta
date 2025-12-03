
package com.telxira.smsportal.meta.core.service.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import com.telxira.smsportal.pricing.core.model.MessageCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PricingAnalyticsServiceTest {

    private WhatsAppAnalyticsClient analyticsClient;
    private MetaAccountRepository metaAccountRepository;

    private PricingAnalyticsService pricingAnalyticsService;

    private RetrievePricingAnalyticsQuery query;
    private MetaAccount metaAccount;

    @BeforeEach
    void setUp() {
        analyticsClient = Mockito.mock(WhatsAppAnalyticsClient.class);
        metaAccountRepository = Mockito.mock(MetaAccountRepository.class);

        pricingAnalyticsService = new PricingAnalyticsService(analyticsClient, metaAccountRepository);

        query = new RetrievePricingAnalyticsQuery(
                "business-account-123",
                AnalyticsGranularity.DAILY,
                Instant.now().minus(7, ChronoUnit.DAYS),
                Instant.now()
        );

        metaAccount = MetaAccount.builder()
                .id(1L)
                .externalId(UUID.randomUUID())
                .businessAccountId("business-account-123")
                .accessToken("test-access-token")
                .build();
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldReturnAnalytics_whenAccountFoundAndClientReturnsData() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = List.of(
                createMessageAnalyticsDataPoint(PricingType.REGULAR, 100L, BigDecimal.valueOf(0.5)),
                createMessageAnalyticsDataPoint(PricingType.FREE_CUSTOMER_SERVICE, 50L, BigDecimal.ZERO)
        );
        PricingAnalytics expectedAnalytics = new PricingAnalytics(dataPoints);

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", query))
                .thenReturn(Mono.just(expectedAnalytics));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .expectNext(expectedAnalytics)
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId("business-account-123");
        verify(analyticsClient).retrievePricingAnalytics("test-access-token", query);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldReturnEmptyMono_whenAccountNotFound() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.empty());

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId("business-account-123");
        verifyNoInteractions(analyticsClient);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldReturnEmptyMono_whenClientReturnsEmptyMono() {
        // Given
        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", query))
                .thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId("business-account-123");
        verify(analyticsClient).retrievePricingAnalytics("test-access-token", query);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldPropagateError_whenClientThrowsError() {
        // Given
        RuntimeException clientException = new RuntimeException("Client error");

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", query))
                .thenReturn(Mono.error(clientException));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .expectError(RuntimeException.class)
                .verify();

        verify(metaAccountRepository).findByBusinessAccountId("business-account-123");
        verify(analyticsClient).retrievePricingAnalytics("test-access-token", query);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldReturnEmptyAnalytics_whenClientReturnsEmptyDataPoints() {
        // Given
        PricingAnalytics emptyAnalytics = new PricingAnalytics(Collections.emptyList());

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", query))
                .thenReturn(Mono.just(emptyAnalytics));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .expectNext(emptyAnalytics)
                .verifyComplete();

        verify(metaAccountRepository).findByBusinessAccountId("business-account-123");
        verify(analyticsClient).retrievePricingAnalytics("test-access-token", query);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldHandleDifferentGranularities() {
        // Given
        RetrievePricingAnalyticsQuery halfHourQuery = new RetrievePricingAnalyticsQuery(
                "business-account-123",
                AnalyticsGranularity.HALF_HOUR,
                Instant.now().minus(24, ChronoUnit.HOURS),
                Instant.now()
        );

        PricingAnalytics analytics = new PricingAnalytics(List.of(
                createMessageAnalyticsDataPoint(PricingType.REGULAR, 25L, BigDecimal.valueOf(0.25))
        ));

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", halfHourQuery))
                .thenReturn(Mono.just(analytics));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(halfHourQuery))
                .expectNext(analytics)
                .verifyComplete();

        verify(analyticsClient).retrievePricingAnalytics("test-access-token", halfHourQuery);
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldHandleLargeDataSet() {
        // Given
        List<MessageAnalyticsDataPoint> largeDataSet = List.of(
                createMessageAnalyticsDataPoint(PricingType.REGULAR, 1000L, BigDecimal.valueOf(50.0)),
                createMessageAnalyticsDataPoint(PricingType.FREE_CUSTOMER_SERVICE, 500L, BigDecimal.ZERO),
                createMessageAnalyticsDataPoint(PricingType.FREE_ENTRY_POINT, 750L, BigDecimal.ZERO),
                createMessageAnalyticsDataPoint(PricingType.REGULAR, 2000L, BigDecimal.valueOf(100.0))
        );
        PricingAnalytics analytics = new PricingAnalytics(largeDataSet);

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(metaAccount));
        when(analyticsClient.retrievePricingAnalytics("test-access-token", query))
                .thenReturn(Mono.just(analytics));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .expectNext(analytics)
                .verifyComplete();
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldUseCorrectAccessToken_whenAccountHasDifferentToken() {
        // Given
        MetaAccount accountWithDifferentToken = MetaAccount.builder()
                .id(2L)
                .externalId(UUID.randomUUID())
                .businessAccountId("business-account-123")
                .accessToken("different-access-token")
                .build();

        PricingAnalytics analytics = new PricingAnalytics(List.of(
                createMessageAnalyticsDataPoint(PricingType.REGULAR, 10L, BigDecimal.valueOf(1.0))
        ));

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(accountWithDifferentToken));
        when(analyticsClient.retrievePricingAnalytics("different-access-token", query))
                .thenReturn(Mono.just(analytics));

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .expectNext(analytics)
                .verifyComplete();

        verify(analyticsClient).retrievePricingAnalytics("different-access-token", query);
        verify(analyticsClient, never()).retrievePricingAnalytics(eq("test-access-token"), any());
    }

    @Test
    void retrievePricingAnalyticsForPeriod_shouldHandleNullAccessToken() {
        // Given
        MetaAccount accountWithNullToken = MetaAccount.builder()
                .id(3L)
                .externalId(UUID.randomUUID())
                .businessAccountId("business-account-123")
                .accessToken(null)
                .build();

        when(metaAccountRepository.findByBusinessAccountId("business-account-123"))
                .thenReturn(Optional.of(accountWithNullToken));
        when(analyticsClient.retrievePricingAnalytics(null, query))
                .thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(query))
                .verifyComplete();

        verify(analyticsClient).retrievePricingAnalytics(null, query);
    }

    private MessageAnalyticsDataPoint createMessageAnalyticsDataPoint(PricingType pricingType, Long volume, BigDecimal cost) {
        return new MessageAnalyticsDataPoint(
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now(),
                "+1234567890",
                "US",
                "tier1",
                pricingType,
                MessageCategory.AUTHENTICATION,
                volume,
                cost
        );
    }
}