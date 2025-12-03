package com.telxira.smsportal.meta.core.service.analytics;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.RetrieveConversationAnalyticsQuery;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link PricingAnalyticsService}
 */
@Deprecated(forRemoval = true)
@Service
@RequiredArgsConstructor
public class ConversationAnalyticsService {

    private final WhatsAppAnalyticsClient analyticsClient;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<ConversationAnalytics> retrieveConversationAnalyticsForPeriod(RetrieveConversationAnalyticsQuery query) {
        return Mono.justOrEmpty(metaAccountRepository.findByBusinessAccountId(query.businessAccountId()))
                .switchIfEmpty(Mono.error(new AccessDeniedException("Cannot find account for business id")))
                .flatMap(account -> Mono.just(analyticsClient.retrieveConversationAnalytics(account.accessToken(), query)));
    }
}
