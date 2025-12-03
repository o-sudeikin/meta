package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.*;
import com.telxira.smsportal.meta.expose.InvoiceDataRequest;
import com.telxira.smsportal.meta.expose.MessageSearchCriteria;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.StatusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetaMessageRepository {

    <T extends MetaMessage> T save(T entity);

    Optional<? extends MetaMessage> findByMetaMessageId(String metaMessageId);

    Optional<? extends MetaMessage> findById(Long id);

    Optional<? extends MetaMessage> findByExternalId(UUID externalId);

    Page<? extends MetaMessage> findByExternalIds(
            UUID accountExternalId, UUID targetExternalId, MessageSearchCriteria criteria, Pageable pageable
    );

    Slice<? extends MetaMessage> findByCampaignId(
            Long campaignId, Pageable pageable
    );

    Optional<? extends MetaMessage> findByExternalIds(
            UUID accountExternalId, UUID targetExternalId, UUID messageExternalId
    );

    Optional<? extends MetaMessage> findByTrackingData(String trackingData);

    List<? extends MetaMessage> findMessagesInRecentStatusesBySourceAndDestinationAndStatusBefore(List<StatusType> recentStatuses,
                                                                                                  String source,
                                                                                                  String destination,
                                                                                                  Instant watermark);

    boolean deleteByExternalId(UUID externalId);

    List<CountedElements> countConversations(String businessAccountId, StatisticsCountFilters filters);

    List<CountedElementsPerDate> countConversationsPerDay(String businessAccountId, StatisticsCountFilters filters);

    List<CountMonthlyStatistics> countConversationsPerMonthByTenant(UUID tenantExternalId, StatisticsCountFilters filters);

    List<CountedElementsPerDate> countConversationsPerDayByTenant(UUID tenantExternalId, StatisticsCountFilters filters);

    List<CountedElements> countConversationsByTenant(UUID tenantExternalId, InvoiceDataRequest filters);


    List<CountedElementsPerDateWithoutCountryCode> countConversationsPerDayWithoutCountryCode(UUID accountExternalId, StatisticsCountFilters filters);

    List<CountedElementsPerDate> countOutgoingDeliveredMessagesPerHour(UUID accountExternalId, StatisticsCountFilters filters);

    List<CountedElements> countMessages(String businessAccountId, StatisticsCountFilters filters);

    List<CampaignMessageStatistics> countMessageStatusByCampaignId(Long campaignId);
}
