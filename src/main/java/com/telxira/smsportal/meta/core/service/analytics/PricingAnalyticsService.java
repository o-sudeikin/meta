package com.telxira.smsportal.meta.core.service.analytics;

import com.telxira.smsportal.meta.core.model.PricingAnalytics;
import com.telxira.smsportal.meta.core.model.RetrievePricingAnalyticsQuery;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PricingAnalyticsService {

    private final WhatsAppAnalyticsClient analyticsClient;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<PricingAnalytics> retrievePricingAnalyticsForPeriod(RetrievePricingAnalyticsQuery query) {
        return Mono.justOrEmpty(
                        metaAccountRepository.findByBusinessAccountId(query.businessAccountId()))
                .flatMap(account ->
                        analyticsClient.retrievePricingAnalytics(account.accessToken(), query));
    }
}
