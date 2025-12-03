package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Deprecated since Meta introduced new pricing analytics
 */
@Disabled
@Deprecated(forRemoval = true)
class ConversationAnalyticsServiceTest {

    private final WhatsAppAnalyticsClient analyticsClient = mock(WhatsAppAnalyticsClient.class);
    private final MetaAccountRepository metaAccountRepository = mock(MetaAccountRepository.class);
    private final ConversationAnalyticsService conversationAnalyticsService = new ConversationAnalyticsService(analyticsClient, metaAccountRepository);

    @Test
    void shouldRetrieveConversationAnalytics() {
        // given
        var businessAccountId = "123456789";
        var accessToken = "accessToken";

        // and
        var query = new RetrieveConversationAnalyticsQuery(
                businessAccountId, AnalyticsGranularity.MONTHLY, Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_789_789_789));
        when(analyticsClient.retrieveConversationAnalytics(accessToken, query))
                .thenReturn(new ConversationAnalytics(
                        List.of(new ConversationAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_700_700_700), 123, ConversationType.FREE_TIER, "PL", 0.123, "SERVICE"),
                                new ConversationAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_700_700_701), Instant.ofEpochSecond(1_789_789_789), 456, ConversationType.REGULAR, "PL", 0.456, "SERVICE"))));
        when(metaAccountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(MetaAccount.builder().accessToken(accessToken).build()));
        // when
        var result = conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(query).block();

        // then
        assertThat(result).isEqualTo(
                new ConversationAnalytics(
                        List.of(new ConversationAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_700_700_700), 123, ConversationType.FREE_TIER, "PL", 0.123, "SERVICE"),
                                new ConversationAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_700_700_701), Instant.ofEpochSecond(1_789_789_789), 456, ConversationType.REGULAR, "PL", 0.456, "SERVICE"))));
    }
}
