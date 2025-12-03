package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.GroupedMessageAnalytics;
import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.PricingType;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import com.telxira.smsportal.pricing.core.model.MessageCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class RetrieveStatisticsAbstractUseCaseTest {

    private MetaAccountRepository metaAccountRepository;

    private TestableRetrieveStatisticsAbstractUseCase useCase;

    @BeforeEach
    void setUp() {
        metaAccountRepository = Mockito.mock(MetaAccountRepository.class);
        PricingAnalyticsService pricingAnalyticsService = Mockito.mock(PricingAnalyticsService.class);

        useCase = new TestableRetrieveStatisticsAbstractUseCase(metaAccountRepository, pricingAnalyticsService);
    }

    @Test
    void getMetaAccount_shouldReturnMetaAccount_whenFoundAndNotDisabled() {
        // Given
        String businessAccountId = "business-123";
        MetaAccount metaAccount = MetaAccount.builder()
                .businessAccountId(businessAccountId)
                .isDisabled(false)
                .build();

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(metaAccount));

        // When
        MetaAccount result = useCase.getMetaAccount(businessAccountId);

        // Then
        assertThat(result).isEqualTo(metaAccount);
        assertThat(result.isDisabled()).isFalse();
    }

    @Test
    void getMetaAccount_shouldThrowMetaNotFoundException_whenNotFound() {
        // Given
        String businessAccountId = "nonexistent-123";

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> useCase.getMetaAccount(businessAccountId))
                .isInstanceOf(MetaNotFoundException.class)
                .hasMessageContaining(businessAccountId);
    }

    @Test
    void getMetaAccount_shouldThrowMetaNotFoundException_whenFoundButDisabled() {
        // Given
        String businessAccountId = "disabled-123";
        MetaAccount disabledAccount = MetaAccount.builder()
                .businessAccountId(businessAccountId)
                .isDisabled(true)
                .build();

        when(metaAccountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(disabledAccount));

        // When & Then
        assertThatThrownBy(() -> useCase.getMetaAccount(businessAccountId))
                .isInstanceOf(MetaNotFoundException.class)
                .hasMessageContaining(businessAccountId);
    }

    @Test
    void toGroupedMessageAnalytics_shouldCalculateCorrectly_withMixedPricingTypes() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(PricingType.FREE_CUSTOMER_SERVICE, 100L),
                createDataPoint(PricingType.REGULAR, 50L),
                createDataPoint(PricingType.FREE_ENTRY_POINT, 75L),
                createDataPoint(PricingType.REGULAR, 25L)
        );

        // When
        GroupedMessageAnalytics result = TestableRetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);

        // Then
        assertThat(result.paidMessageCount()).isEqualTo(75L); // 50 + 25
        assertThat(result.freeMessageCount()).isEqualTo(175L); // 100 + 75
        assertThat(result.messageCount()).isEqualTo(250L); // 75 + 175
    }

    @Test
    void toGroupedMessageAnalytics_shouldHandleOnlyPaidMessages() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(PricingType.REGULAR, 100L),
                createDataPoint(PricingType.REGULAR, 200L)
        );

        // When
        GroupedMessageAnalytics result = TestableRetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);

        // Then
        assertThat(result.paidMessageCount()).isEqualTo(300L);
        assertThat(result.freeMessageCount()).isEqualTo(0L);
        assertThat(result.messageCount()).isEqualTo(300L);
    }

    @Test
    void toGroupedMessageAnalytics_shouldHandleOnlyFreeMessages() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(PricingType.FREE_CUSTOMER_SERVICE, 150L),
                createDataPoint(PricingType.FREE_ENTRY_POINT, 250L)
        );

        // When
        GroupedMessageAnalytics result = TestableRetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);

        // Then
        assertThat(result.paidMessageCount()).isEqualTo(0L);
        assertThat(result.freeMessageCount()).isEqualTo(400L);
        assertThat(result.messageCount()).isEqualTo(400L);
    }

    @Test
    void toGroupedMessageAnalytics_shouldHandleEmptyList() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = Collections.emptyList();

        // When
        GroupedMessageAnalytics result = TestableRetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);

        // Then
        assertThat(result.paidMessageCount()).isEqualTo(0L);
        assertThat(result.freeMessageCount()).isEqualTo(0L);
        assertThat(result.messageCount()).isEqualTo(0L);
    }

    @Test
    void toGroupedMessageAnalytics_shouldHandleZeroVolumes() {
        // Given
        List<MessageAnalyticsDataPoint> dataPoints = Arrays.asList(
                createDataPoint(PricingType.REGULAR, 0L),
                createDataPoint(PricingType.FREE_CUSTOMER_SERVICE, 0L)
        );

        // When
        GroupedMessageAnalytics result = TestableRetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);

        // Then
        assertThat(result.paidMessageCount()).isEqualTo(0L);
        assertThat(result.freeMessageCount()).isEqualTo(0L);
        assertThat(result.messageCount()).isEqualTo(0L);
    }

    private MessageAnalyticsDataPoint createDataPoint(PricingType pricingType, Long volume) {
        return new MessageAnalyticsDataPoint(
                Instant.now(),
                Instant.now(),
                "+1234567890",
                "US",
                "0:1000",
                pricingType,
                MessageCategory.AUTHENTICATION,
                volume,
                BigDecimal.valueOf(0.1)
        );
    }

    // Test implementation to access protected methods
    private static class TestableRetrieveStatisticsAbstractUseCase extends RetrieveStatisticsAbstractUseCase {

        public TestableRetrieveStatisticsAbstractUseCase(MetaAccountRepository metaAccountRepository,
                                                         PricingAnalyticsService pricingAnalyticsService) {
            super(metaAccountRepository, pricingAnalyticsService);
        }

        @Override
        protected com.telxira.smsportal.meta.core.model.RetrievePricingAnalyticsQuery createQuery(MetaAccount metaAccount, TimeZone timeZone) {
            return null; // Not needed for testing protected methods
        }

        // Expose protected methods for testing
        @Override
        public MetaAccount getMetaAccount(String businessAccountId) {
            return super.getMetaAccount(businessAccountId);
        }

        public static GroupedMessageAnalytics toGroupedMessageAnalytics(List<MessageAnalyticsDataPoint> dataPoints) {
            return RetrieveStatisticsAbstractUseCase.toGroupedMessageAnalytics(dataPoints);
        }
    }
}