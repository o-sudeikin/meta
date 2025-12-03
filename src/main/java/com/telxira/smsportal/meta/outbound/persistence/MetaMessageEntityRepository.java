package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.message.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MetaMessageEntityRepository extends JpaRepository<MetaMessage, Long>, JpaSpecificationExecutor<MetaMessage> {

    Optional<? extends MetaMessage> findByMetaMessageId(String metaMessageId);

    Optional<? extends MetaMessage> findByExternalId(UUID externalId);

    Optional<? extends MetaMessage> findByTrackingData(String trackingData);

    Optional<? extends MetaMessage> findByTarget_PhoneNumber_ExternalIdAndTarget_ExternalIdAndExternalId(
            UUID accountExternalId, UUID targetExternalId, UUID messageExternalId
    );

    List<MetaMessageExternalId> findByTarget_PhoneNumber_ExternalIdAndTarget_ExternalIdAndDirectionAndCreatedAtAfter(
            UUID accountExternalId, UUID targetExternalId, MessageDirection direction, Instant createdAt
    );

    @Query(value = """
            select wam.*
            from
            meta_message wam
                join meta_target wat on wam.target_id = wat.id
                join meta_phone_number mpn on wat.phone_number_id = mpn.id
                join meta_account waa on  mpn.account_id = waa.id
                join (select wams.message_id as max_message_id,
                             wams.message_status as max_message_status,
                             max(wams.status_timestamp) as max_status_timestamp
                      from meta_message_status wams
                      group by wams.message_id,
                             wams.message_status,
                             wams.status_timestamp
                       ) was on was.max_message_id = wam.id
            where wam.direction = 'OUTGOING'
                and wam.recent_status = was.max_message_status
                and wam.recent_status in :recentStatuses
                and mpn.from_phone_number_id = :source
                and wat.target_phone_number = :destination
                and was.max_status_timestamp < :watermark  
            """, nativeQuery = true)
    List<? extends MetaMessage> findMessagesInRecentStatusesBySourceAndDestinationAndStatusBefore(
            @Param("recentStatuses") List<String> recentStatuses,
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("watermark") Instant watermark
    );

    long deleteByExternalId(UUID externalId);

    @Query(
            value = """
                    select
                        c.country_code as countryCode,
                        c.category as category,
                        count(c.id) as count
                    from (
                        select t.country_code,
                               msd.conversation_category as category,
                               min(msd.status_timestamp) as first_delivered_at,
                               msd.conversation_id as id
                        from meta_account a
                                 join meta_phone_number p on a.id = p.account_id
                                 join meta_target t on p.id = t.phone_number_id
                                 join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                                 join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                        where a.business_account_id = :businessAccountId
                        group by t.country_code, msd.conversation_category, msd.conversation_id
                    ) as c
                    where c.first_delivered_at between :from and :to
                    group by c.country_code, c.category
                    having count > 0
                    order by c.country_code, c.category;

                                        """,
            nativeQuery = true
    )
    List<CountedElements> countConversations(
            @Param("businessAccountId") String businessAccountId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
                    select date_format(msd.status_timestamp, '%Y-%m-%dT00:00:00') as date,
                           t.country_code as countryCode,
                           msd.conversation_category as category,
                           count(distinct msd.conversation_id) as count
                    from meta_account a
                             join meta_phone_number p on a.id = p.account_id
                             join meta_target t on p.id = t.phone_number_id
                             join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                             join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where a.business_account_id = :businessAccountId
                        and msd.status_timestamp between :from and :to
                    group by category, date, countryCode
                    order by date, count desc

                                        """,
            nativeQuery = true
    )
    List<CountedElementsPerDate> countConversationsPerDay(
            @Param("businessAccountId") String businessAccountId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );


    @Query(
            value = """
                    select date_format(msd.status_timestamp, '%Y-%m-%dT00:00:00') as date,
                           t.country_code                                         as countryCode,
                           msd.conversation_category                              as category,
                           count(distinct msd.conversation_id)                    as count
                    from meta_tenant tenant
                             join meta_account a on a.tenant_id = tenant.id
                             join meta_phone_number pn on a.id = pn.account_id
                             join meta_target t on pn.id = t.phone_number_id
                             join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                             join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where tenant.external_id = :tenantExternalId
                        and msd.status_timestamp between :from and :to
                    group by category, date, countryCode
                    order by date, count desc
                    """,
            nativeQuery = true
    )
    List<CountedElementsPerDate> countConversationsPerDayByTenant(
            @Param("tenantExternalId") String tenantExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
                    select MONTH(msd.status_timestamp)                            as month,
                           count(distinct msd.conversation_id)                    as count
                    from meta_tenant tenant
                             join meta_account a on a.tenant_id = tenant.id
                             join meta_phone_number pn on pn.account_id = a.id
                             join meta_target t on pn.id = t.phone_number_id
                             join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                             join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where tenant.external_id = :tenantExternalId
                        and msd.status_timestamp between :from and :to
                    group by month
                    order by month, count desc
                    """,
            nativeQuery = true
    )
    List<CountMonthlyStatistics> countConversationsPerMonthByTenant(
            @Param("tenantExternalId") String tenantExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
                    select
                           t.country_code                                         as countryCode,
                           msd.conversation_category                              as category,
                           count(distinct msd.conversation_id)                    as count
                    from meta_tenant tenant
                             join meta_account a on a.tenant_id = tenant.id
                             join meta_phone_number pn on pn.account_id = a.id
                             join meta_target t on pn.id = t.phone_number_id
                             join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                             join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where tenant.external_id = :tenantExternalId
                        and msd.status_timestamp between :from and :to
                    group by category, countryCode
                    order by count desc
                    """,
            nativeQuery = true
    )
    List<CountedElements> countConversationsByTenant(
            @Param("tenantExternalId") String tenantExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );


    @Query(
            value = """

                                        select month(msd.status_timestamp) as month,
                      t.country_code AS countryCode,
                      msd.conversation_category as category,
                      count(distinct msd.conversation_id) as count
                    from
                      meta_tenant tenant
                      join meta_account a ON a.tenant_id = tenant.id
                      join meta_phone_number pn on pn.account_id = a.id
                      join meta_target t ON pn.id = t.phone_number_id
                      join meta_message m ON t.id = m.target_id AND m.direction = 'OUTGOING'
                      join meta_message_status msd ON m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where
                      tenant.external_id = :tenantExternalId
                                            and msd.status_timestamp between :from and :to
                    GROUP BY
                      month, t.country_code, msd.conversation_category
                    ORDER BY
                      month, count DESC;""",
            nativeQuery = true
    )
    List<CountedElementsPerDateWithoutCountryCode> countConversationsPerDayWithoutCountryCode(
            @Param("tenantExternalId") String tenantExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
                    select
                        t.country_code as countryCode,
                        date_format(msd.status_timestamp, '%Y-%m-%dT%H:00:00') as date,
                        msd.conversation_category as category,
                        count(distinct m.id) as count
                    from meta_account a
                        join meta_phone_number p on a.id = p.account_id
                        join meta_target t on p.id = t.phone_number_id
                        join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                        join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where a.business_account_id = :businessAccountId
                        and msd.status_timestamp between :from and :to
                    group by category, date, countryCode
                    order by date, count desc

                                        """,
            nativeQuery = true
    )
    List<CountedElementsPerDate> countOutgoingDeliveredMessagesPerHour(
            @Param("businessAccountId") String tenantExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
                    select date_format(msd.status_timestamp, '%Y-%m-%dT00:00:00') as date,
                           msd.conversation_category                              as category,
                           count(distinct m.id)                                   as count
                    from meta_account a
                             join meta_target t on a.id = t.account_id
                             join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                             join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
                    where a.external_id = :accountExternalId
                        and msd.status_timestamp between :from and :to
                    group by category, date
                    order by date, count desc
                    """,
            nativeQuery = true
    )
    List<CountedElementsPerDate> countOutgoingDeliveredMessagesPerDay(
            @Param("accountExternalId") String accountExternalId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(
            value = """
            select
                t.country_code                                         as countryCode,
                msd.conversation_category                              as category,
                count(distinct m.id)                                   as count
            from meta_account a
                     join meta_phone_number p on a.id = p.account_id  -- Poprawione złączenie z meta_phone_number
                     join meta_target t on p.id = t.phone_number_id
                     join meta_message m on t.id = m.target_id and m.direction = 'OUTGOING'
                     join meta_message_status msd on m.id = msd.message_id and msd.message_status = 'DELIVERED'
            where a.business_account_id = :businessAccountId
                and msd.status_timestamp between :from and :to
            group by category, countryCode
            order by count desc
            """,
            nativeQuery = true
    )
    List<CountedElements> countOutgoingDeliveredMessages(
            @Param("businessAccountId") String businessAccountId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );


    @Query(value = """
            SELECT m.recent_status as lastEvent, count(c.campaign_id) as count
            FROM meta_message_campaign c
                     JOIN meta_message m on m.id = c.message_id
            WHERE c.campaign_id = :campaignId
            GROUP BY m.recent_status
            ORDER BY count DESC, lastEvent;
                  """, nativeQuery = true
    )
    List<CampaignMessageStatistics> countMessagesStatusByCampaignId(
            @Param("campaignId") Long campaignId
    );

    Slice<MetaMessage> getAllByCampaignId(Long campaignId, Pageable pageable);
}
