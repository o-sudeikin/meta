package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.*;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Slf4j
public class WhatsAppAnalyticsClient {
    private static final String FIELD_PRICING_ANALYTICS = "pricing_analytics";

    private final WhatsAppAnalyticsRestClient analyticsRestClient;
    private final WhatsAppAnalyticsMapper analyticsMapper;
    private final WhatsAppMessagesAnalyticsMapper messagesAnalyticsMapper;

    public Mono<PricingAnalytics> retrievePricingAnalytics(String accessToken, RetrievePricingAnalyticsQuery query) {
        Map<String, String> filteringParameters = Map.of(
                "start", Long.toString(query.start().getEpochSecond()),
                "end", Long.toString(query.end().getEpochSecond()),
                "granularity", query.granularity().name(),
                "dimensions", "[\"PRICING_CATEGORY\", \"PRICING_TYPE\", \"COUNTRY\", \"PHONE\", \"TIER\"]");

        try {
            var pricingAnalyticsResponse = analyticsRestClient.getPricingAnalytics(
                            query.businessAccountId(), accessToken, toFieldsParameter(FIELD_PRICING_ANALYTICS, filteringParameters))
                    .toFuture();
            return Mono.fromFuture(pricingAnalyticsResponse)
                    .map(messagesAnalyticsMapper::map);
        } catch (FeignException e) {
            throw new MetaAnalyticsException(query.businessAccountId(), e);
        }
    }

    @Deprecated(forRemoval = true)
    public ConversationAnalytics retrieveConversationAnalytics(String accessToken, RetrieveConversationAnalyticsQuery query) {
        Map<String, String> filteringParameters = Map.of(
                "start", Long.toString(query.start().getEpochSecond()),
                "end", Long.toString(query.end().getEpochSecond()),
                "granularity", query.granularity().name(),
                "dimensions", "[\"CONVERSATION_TYPE\", \"CONVERSATION_CATEGORY\", \"COUNTRY\"]");

        try {
            var conversationAnalyticsResponse = analyticsRestClient
                    .getConversationAnalytics(
                            query.businessAccountId(), accessToken, toFieldsParameter("conversation_analytics", filteringParameters))
                    .toFuture()
                    .get();

            return analyticsMapper.map(conversationAnalyticsResponse);
        } catch (FeignException | InterruptedException | ExecutionException e) {
            throw new MetaAnalyticsException(query.businessAccountId(), e);
        }
    }

    @Deprecated
    public MessagingAnalytics retrieveMessagingAnalytics(
            String businessAccountId, String accessToken, RetrieveMessagingAnalyticsQuery query) {
        var filteringParameters = Map.of(
                "start", Long.toString(query.start().getEpochSecond()),
                "end", Long.toString(query.end().getEpochSecond()),
                "granularity", query.granularity().name());

        try {
            var messagingAnalyticsResponse = analyticsRestClient
                    .getMessagingAnalytics(businessAccountId, accessToken, toFieldsParameter("analytics", filteringParameters))
                    .toFuture()
                    .get();

            return analyticsMapper.map(messagingAnalyticsResponse);
        } catch (FeignException | InterruptedException | ExecutionException e) {
            throw new MetaAnalyticsException(businessAccountId, e);
        }
    }

    private static String toFieldsParameter(String field, Map<String, String> filteringParameters) {
        return field + "." + filteringParameters.entrySet().stream()
                .map(entry -> entry.getKey() + "(" + entry.getValue() + ")")
                .collect(Collectors.joining("."));
    }
}
