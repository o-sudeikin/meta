package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.service.analytics.MessagingAnalyticsService;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessagingAnalyticsServiceTest {

    private final WhatsAppAnalyticsClient analyticsClient = mock(WhatsAppAnalyticsClient.class);
    private final MetaAccountRepository accountRepository = mock(MetaAccountRepository.class);
    private final MessagingAnalyticsService messagingAnalyticsService =
            new MessagingAnalyticsService(analyticsClient, accountRepository);

    @Test
    void shouldRetrieveMessagingAnalytics() {
        // given
        var businessAccountId = "123456789";
        var accessToken = "accessToken";
        when(accountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.of(
                        MetaAccount.builder()
                                .businessAccountId(businessAccountId)
                                .accessToken(accessToken)
                                .build()));

        // and
        var query = new RetrieveMessagingAnalyticsQuery(
                businessAccountId, MessagingAnalyticsGranularity.MONTH, Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_789_789_789));
        when(analyticsClient.retrieveMessagingAnalytics(businessAccountId, accessToken, query))
                .thenReturn(
                        new MessagingAnalytics(
                                List.of("123456789"),
                                List.of("US"),
                                MessagingAnalyticsGranularity.MONTH,
                                List.of(new MessagingAnalyticsDataPoint(
                                                Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_700_700_700), 456, 123),
                                        new MessagingAnalyticsDataPoint(
                                                Instant.ofEpochSecond(1_700_700_701), Instant.ofEpochSecond(1_789_789_789), 456, 123))));

        // when
        var result = messagingAnalyticsService.retrieveMessagingAnalyticsForPeriod(query);

        // then
        assertThat(result).isEqualTo(
                new MessagingAnalytics(
                        List.of("123456789"),
                        List.of("US"),
                        MessagingAnalyticsGranularity.MONTH,
                        List.of(new MessagingAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_678_678_678), Instant.ofEpochSecond(1_700_700_700), 456, 123),
                                new MessagingAnalyticsDataPoint(
                                        Instant.ofEpochSecond(1_700_700_701), Instant.ofEpochSecond(1_789_789_789), 456, 123))));
    }

    @Test
    void shouldFailToRetrieveMessagingAnalyticsWhenMetaAccountAbsent() {
        // given
        var businessAccountId = "123456789";
        when(accountRepository.findByBusinessAccountId(businessAccountId))
                .thenReturn(Optional.empty());
        var query = new RetrieveMessagingAnalyticsQuery(
                businessAccountId, MessagingAnalyticsGranularity.MONTH, Instant.ofEpochSecond(0), Instant.ofEpochSecond(1));

        // when-then
        assertThatThrownBy(
                () -> messagingAnalyticsService.retrieveMessagingAnalyticsForPeriod(query))
                .isInstanceOf(MetaNotFoundException.class);
    }
}
