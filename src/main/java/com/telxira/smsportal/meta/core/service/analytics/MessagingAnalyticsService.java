package com.telxira.smsportal.meta.core.service.analytics;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessagingAnalyticsService {

    private final WhatsAppAnalyticsClient analyticsClient;
    private final MetaAccountRepository metaAccountRepository;

    public MessagingAnalytics retrieveMessagingAnalyticsForPeriod(RetrieveMessagingAnalyticsQuery query)
            throws MetaAnalyticsException {
        MetaAccount account = getMetaAccount(query.businessAccountId());

        return analyticsClient.retrieveMessagingAnalytics(
                account.businessAccountId(), account.accessToken(), query);
    }

    private MetaAccount getMetaAccount(String externalId) {
        return metaAccountRepository.findByBusinessAccountId(externalId)
                .orElseThrow(() -> new MetaNotFoundException(MetaPhoneNumber.class.toString(), externalId.toString()));
    }
}
