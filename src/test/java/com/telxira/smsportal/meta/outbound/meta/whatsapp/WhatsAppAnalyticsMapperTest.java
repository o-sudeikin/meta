package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.ConversationType;
import com.telxira.smsportal.meta.core.model.MessagingAnalytics;
import com.telxira.smsportal.meta.core.model.MessagingAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.MessagingAnalyticsGranularity;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse.WhatsAppConversationAnalytics;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse.WhatsAppConversationAnalyticsData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse.WhatsAppConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsGranularity;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse.WhatsAppMessagingAnalytics;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse.WhatsAppMessagingAnalyticsDataPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;

class WhatsAppAnalyticsMapperTest {

    private final WhatsAppAnalyticsMapper whatsAppAnalyticsMapper = new WhatsAppAnalyticsMapper();

    @Test
    void shouldMapConversationAnalytics() {
        // given
        var conversationAnalyticsResponse = new WhatsAppConversationAnalyticsResponse(
                new WhatsAppConversationAnalytics(
                        List.of(new WhatsAppConversationAnalyticsData(
                                List.of(new WhatsAppConversationAnalyticsDataPoint(
                                        Instant.ofEpochSecond(0), Instant.ofEpochSecond(1), 123, "123456789", "US", WhatsAppConversationType.REGULAR,"AUTHENTICATION", 0.123))))));

        // when
        var result = whatsAppAnalyticsMapper.map(conversationAnalyticsResponse);

        // then
        assertThat(result).isEqualTo(
                new ConversationAnalytics(
                        List.of(new ConversationAnalyticsDataPoint(
                                Instant.ofEpochSecond(0), Instant.ofEpochSecond(1), 123, ConversationType.REGULAR,"US", 0.123, "AUTHENTICATION"))));
    }

    @ParameterizedTest
    @MethodSource("conversationAnalyticsWithMissingData")
    void shouldMapConversationAnalyticsWithMissingData(
            WhatsAppConversationAnalyticsResponse conversationAnalyticsResponse) {
        // when
        var result = whatsAppAnalyticsMapper.map(conversationAnalyticsResponse);

        // then
        assertEquals(result, new ConversationAnalytics(List.of()));
    }

    private static Stream<Arguments> conversationAnalyticsWithMissingData() {
        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of(new WhatsAppConversationAnalyticsResponse(null)),
                Arguments.of(new WhatsAppConversationAnalyticsResponse(new WhatsAppConversationAnalytics(null))),
                Arguments.of(new WhatsAppConversationAnalyticsResponse(new WhatsAppConversationAnalytics(List.of()))));
    }

    @Test
    void shouldMapMessagingAnalytics() {
        // given
        var messagingAnalyticsResponse = new WhatsAppMessagingAnalyticsResponse(
                new WhatsAppMessagingAnalytics(
                        List.of("123456789"),
                        List.of("US"),
                        WhatsAppMessagingAnalyticsGranularity.MONTH,
                        List.of(new WhatsAppMessagingAnalyticsDataPoint(
                                Instant.ofEpochSecond(0), Instant.ofEpochSecond(1), 456, 123))));

        // when
        var result = whatsAppAnalyticsMapper.map(messagingAnalyticsResponse);

        // then
        assertThat(result).isEqualTo(
                new MessagingAnalytics(
                        List.of("123456789"),
                        List.of("US"),
                        MessagingAnalyticsGranularity.MONTH,
                        List.of(new MessagingAnalyticsDataPoint(
                                Instant.ofEpochSecond(0), Instant.ofEpochSecond(1), 456, 123))));
    }

    @ParameterizedTest
    @MethodSource("messagingAnalyticsWithMissingData")
    void shouldMapMessagingAnalyticsWithMissingData(
            WhatsAppMessagingAnalyticsResponse messagingAnalyticsResponse, MessagingAnalytics messagingAnalytics) {
        // when
        var result = whatsAppAnalyticsMapper.map(messagingAnalyticsResponse);

        // then
        assertThat(result).isEqualTo(messagingAnalytics);
    }

    private static Stream<Arguments> messagingAnalyticsWithMissingData() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(new WhatsAppMessagingAnalyticsResponse(null), null),
                Arguments.of(
                        new WhatsAppMessagingAnalyticsResponse(
                                new WhatsAppMessagingAnalytics(
                                        List.of("123456789"),
                                        List.of("US"),
                                        WhatsAppMessagingAnalyticsGranularity.MONTH,
                                        List.of())),
                        new MessagingAnalytics(
                                List.of("123456789"), List.of("US"), MessagingAnalyticsGranularity.MONTH, List.of())));
    }
}
