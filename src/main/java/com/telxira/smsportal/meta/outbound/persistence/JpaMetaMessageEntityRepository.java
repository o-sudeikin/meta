package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.message.*;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.expose.InvoiceDataRequest;
import com.telxira.smsportal.meta.expose.MessageSearchCriteria;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.StatusType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.outbound.persistence.JpaWhatsAppMessageSpecificationsBuilder.findMessagesByExternalIdsSpecification;

@RequiredArgsConstructor
public class JpaMetaMessageEntityRepository implements MetaMessageRepository {

    private final MetaMessageEntityRepository repository;

    @Override
    public <T extends MetaMessage> T save(T entity) {
        return repository.save(entity);
    }

    @Override
    public Optional<? extends MetaMessage> findByMetaMessageId(String metaMessageId) {
        return repository.findByMetaMessageId(metaMessageId);
    }

    @Override
    public Optional<? extends MetaMessage> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<? extends MetaMessage> findByExternalId(UUID externalId) {
        return repository.findByExternalId(externalId);
    }

    @Override
    public Page<? extends MetaMessage> findByExternalIds(UUID accountExternalId, UUID targetExternalId, MessageSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(
                findMessagesByExternalIdsSpecification(accountExternalId, targetExternalId, criteria),
                pageable
        );
    }

    @Override
    public Slice<? extends MetaMessage> findByCampaignId(Long campaignId, Pageable pageable) {
        return repository.getAllByCampaignId(campaignId, pageable);
    }

    @Override
    public Optional<? extends MetaMessage> findByExternalIds(UUID accountExternalId, UUID targetExternalId, UUID messageExternalId) {
        return repository.findByTarget_PhoneNumber_ExternalIdAndTarget_ExternalIdAndExternalId(accountExternalId, targetExternalId, messageExternalId);
    }

    @Override
    public Optional<? extends MetaMessage> findByTrackingData(String trackingData) {
        return repository.findByTrackingData(trackingData);
    }

    @Override
    public List<? extends MetaMessage> findMessagesInRecentStatusesBySourceAndDestinationAndStatusBefore(List<StatusType> recentStatuses, String source, String destination, Instant watermark) {
        return repository.findMessagesInRecentStatusesBySourceAndDestinationAndStatusBefore(
                recentStatuses.stream().map(Enum::name).toList(),
                source,
                destination,
                watermark
        );
    }

    @Override
    public boolean deleteByExternalId(UUID externalId) {
        return repository.deleteByExternalId(externalId) > 0;
    }

    @Override
    public List<CountedElements> countConversations(String businessAccountId, StatisticsCountFilters filters) {
        return repository.countConversations(businessAccountId, filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElementsPerDate> countConversationsPerDay(String businessAccountId, StatisticsCountFilters filters) {
        return repository.countConversationsPerDay(businessAccountId, filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountMonthlyStatistics> countConversationsPerMonthByTenant(UUID tenantExternalId, StatisticsCountFilters filters) {
        return repository.countConversationsPerMonthByTenant(tenantExternalId.toString(), filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElementsPerDate> countConversationsPerDayByTenant(UUID tenantExternalId, StatisticsCountFilters filters) {
        return repository.countConversationsPerDayByTenant(tenantExternalId.toString(), filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElements> countConversationsByTenant(UUID tenantExternalId, InvoiceDataRequest filters) {
        return repository.countConversationsByTenant(tenantExternalId.toString(), filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElementsPerDateWithoutCountryCode> countConversationsPerDayWithoutCountryCode(UUID tenantExternalId, StatisticsCountFilters filters) {
        return repository.countConversationsPerDayWithoutCountryCode(tenantExternalId.toString(), filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElementsPerDate> countOutgoingDeliveredMessagesPerHour(UUID accountExternalId, StatisticsCountFilters filters) {
        return repository.countOutgoingDeliveredMessagesPerHour(accountExternalId.toString(), filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CountedElements> countMessages(String businessAccountId, StatisticsCountFilters filters) {
        return repository.countOutgoingDeliveredMessages(businessAccountId, filters.getInstanceFrom(), filters.getInstanceTo());
    }

    @Override
    public List<CampaignMessageStatistics> countMessageStatusByCampaignId(Long campaignId) {
        return repository.countMessagesStatusByCampaignId(campaignId);
    }
}
