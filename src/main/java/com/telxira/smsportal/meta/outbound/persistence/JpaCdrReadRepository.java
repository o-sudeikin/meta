package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.require.CdrReadRepository;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrDTO;
import com.telxira.smsportal.meta.expose.CdrFilter;
import com.telxira.smsportal.meta.expose.CdrFilterV2;
import com.telxira.smsportal.meta.util.DateTimeUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.Tuple;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
class JpaCdrReadRepository implements CdrReadRepository {

    private static final String RECEIVER = "receiver";
    private static final String DESTINATION = "destination";
    private static final String ACCOUNT = "account";

    private static final String RAW_QUERY = """
            SELECT
                  mm.id AS message_id,
                  mm.created_at AS sent_time,
                  mm.recent_status AS status,
                  mm.updated_at AS status_time,
                  CASE WHEN mm.direction = 'INCOMING' THEN ma.name ELSE mt.target_phone_number END AS receiver,
                  CASE WHEN mm.direction = 'INCOMING' THEN mt.target_phone_number ELSE ma.name END AS sender_id,
                  mm.direction,
                  ma.business_account_id as account,
                  ddc.name AS destination,
                  mm.status_details as status_details
                FROM meta_message mm
                JOIN meta_target mt ON mt.id = mm.target_id
                JOIN meta_phone_number mph ON mph.id = mt.phone_number_id
                JOIN meta_account ma ON ma.id = mph.account_id
                JOIN meta_tenant mten ON mten.id = ma.tenant_id
                LEFT JOIN dictionary_dial_code ddc ON ddc.dial_code = mt.country_code
            WHERE
                1 = 1
            """;

    private final EntityManager entityManager;

    @Override
    public Slice<CdrDTO> findCdrs(TenantId tenantId, CdrFilter cdrFilter, Pageable pageable) {
        String baseQuery = RAW_QUERY;
        List<Object> parameters = new ArrayList<>();
        int paramIndex = 1;

        // Adding tenantId filter
        if (tenantId != null) {
            baseQuery += " AND mten.external_id = ?" + paramIndex++;
            parameters.add(tenantId.value().toString());
        }

        // Adding other filters
        if (cdrFilter.getCreationDateAfter() != null) {
            baseQuery += " AND mm.created_at >= ?" + paramIndex++;
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.getCreationDateAfter()));
        }
        if (cdrFilter.getCreationDateBefore() != null) {
            baseQuery += " AND mm.created_at <= ?" + paramIndex++;
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.getCreationDateBefore()));
        }
        if (cdrFilter.getSender() != null) {
            baseQuery += " AND LOWER(CASE WHEN mm.direction = 'INCOMING' THEN mt.target_phone_number ELSE ma.name END) LIKE LOWER(?" + paramIndex++ + ")";
            parameters.add("%" + cdrFilter.getSender() + "%");
        }
        if (cdrFilter.getReceiver() != null) {
            baseQuery += " AND LOWER(CASE WHEN mm.direction = 'INCOMING' THEN ma.name ELSE mt.target_phone_number END) LIKE LOWER(?" + paramIndex++ + ")";
            parameters.add("%" + cdrFilter.getReceiver() + "%");
        }
        if (cdrFilter.getDestination() != null) {
            baseQuery += " AND LOWER(ddc.name) LIKE LOWER(?" + paramIndex++ + ")";
            parameters.add("%" + cdrFilter.getDestination() + "%");
        }
        if (cdrFilter.getAccount() != null) {
            baseQuery += " AND LOWER(ma.id LIKE LOWER(?" + paramIndex++ + ")";
            parameters.add("%" + cdrFilter.getAccount() + "%");
        }
        if (cdrFilter.getRate() != null) {
            baseQuery += " AND mmr.rate = ?" + paramIndex++;
            parameters.add(cdrFilter.getRate());
        }
        if (cdrFilter.getLastStatusTimeAfter() != null) {
            baseQuery += " AND mm.updated_at >= ?" + paramIndex++;
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.getLastStatusTimeAfter()));
        }
        if (cdrFilter.getLastStatusTimeBefore() != null) {
            baseQuery += " AND mm.updated_at <= ?" + paramIndex++;
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.getLastStatusTimeBefore()));
        }
        if (cdrFilter.getLastStatus() != null) {
            baseQuery += " AND mm.recent_status = ?" + paramIndex++;
            parameters.add(cdrFilter.getLastStatus());
        }
        if (cdrFilter.getStatusDetails() != null) {
            baseQuery += " AND LOWER(mm.status_details) LIKE LOWER(?" + paramIndex++ + ")";
            parameters.add("%" + cdrFilter.getStatusDetails() + "%");
        }

        return executeQuery(baseQuery, parameters, pageable, paramIndex);
    }

    @Override
    public Slice<CdrDTO> findCdrsV2(TenantId tenantId, CdrFilterV2 cdrFilter, Pageable pageable) {
        String baseQuery = RAW_QUERY;
        List<Object> parameters = new ArrayList<>();
        AtomicInteger paramIndex = new AtomicInteger(1);

        // TenantId filter first
        if (tenantId != null) {
            baseQuery += " AND mten.external_id = ?" + paramIndex.getAndIncrement();
            parameters.add(tenantId.value().toString());
        }

        // Date filters
        if (cdrFilter.sendingTimeFrom() != null) {
            baseQuery += " AND mm.created_at >= ?" + paramIndex.getAndIncrement();
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.sendingTimeFrom()));
        }
        if (cdrFilter.sendingTimeTo() != null) {
            baseQuery += " AND mm.created_at <= ?" + paramIndex.getAndIncrement();
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.sendingTimeTo()));
        }
        if (cdrFilter.lastStatusTimeFrom() != null) {
            baseQuery += " AND mm.updated_at >= ?" + paramIndex.getAndIncrement();
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.lastStatusTimeFrom()));
        }
        if (cdrFilter.lastStatusTimeTo() != null) {
            baseQuery += " AND mm.updated_at <= ?" + paramIndex.getAndIncrement();
            parameters.add(DateTimeUtil.toUtcTimestamp(cdrFilter.lastStatusTimeTo()));
        }

        // Set-based filters using IN clauses (works in both MySQL and PostgreSQL)
        if (cdrFilter.statuses() != null && !cdrFilter.statuses().isEmpty()) {
            String placeholders = cdrFilter.statuses().stream()
                    .map(status -> "?" + paramIndex.getAndIncrement())
                    .collect(Collectors.joining(","));
            baseQuery += " AND mm.recent_status IN (" + placeholders + ")";
            cdrFilter.statuses().forEach(status -> parameters.add(status.name()));
        }

        if (cdrFilter.senderIds() != null && !cdrFilter.senderIds().isEmpty()) {
            String placeholders = cdrFilter.senderIds().stream()
                    .map(senderId -> "?" + paramIndex.getAndIncrement())
                    .collect(Collectors.joining(","));
            baseQuery += " AND ma.name IN (" + placeholders + ")";
            parameters.addAll(cdrFilter.senderIds());
        }

        if (cdrFilter.destinations() != null && !cdrFilter.destinations().isEmpty()) {
            String placeholders = cdrFilter.destinations().stream()
                    .map(dest -> "?" + paramIndex.getAndIncrement())
                    .collect(Collectors.joining(","));
            baseQuery += " AND ddc.name IN (" + placeholders + ")";
            parameters.addAll(cdrFilter.destinations());
        }

        if (cdrFilter.accounts() != null && !cdrFilter.accounts().isEmpty()) {
            String placeholders = cdrFilter.accounts().stream()
                    .map(account -> "?" + paramIndex.getAndIncrement())
                    .collect(Collectors.joining(","));
            baseQuery += " AND ma.business_account_id IN (" + placeholders + ")";
            parameters.addAll(cdrFilter.accounts());
        }

        return executeQuery(baseQuery, parameters, pageable, paramIndex.get());
    }

    private Slice<CdrDTO> executeQuery(String baseQuery, List<Object> parameters, Pageable pageable, int paramIndex) {
        String sortedCdrSql = constructSortedQuery(baseQuery, pageable.getSort());
        sortedCdrSql += " LIMIT ?" + paramIndex++ + " OFFSET ?" + paramIndex;

        Query query = entityManager.createNativeQuery(sortedCdrSql, Tuple.class);

        for (int i = 0; i < parameters.size(); i++) {
            query.setParameter(i + 1, parameters.get(i));
        }

        query.setParameter(parameters.size() + 1, pageable.getPageSize() + 1); // Add +1 to the slice limit to check if there's a next slice
        query.setParameter(parameters.size() + 2, pageable.getOffset());

        @SuppressWarnings("unchecked")
        List<Tuple> resultList = query.getResultList();

        boolean hasNext = resultList.size() > pageable.getPageSize();
        if (hasNext) {
            resultList.remove(resultList.size() - 1);// If there is next slice, remove the extra element added for hasNext check (to fit the slice size)
        }

        List<CdrDTO> cdrList = resultList.stream()
                .map(this::mapTupleToCdrDTO)
                .toList();

        return new SliceImpl<>(cdrList, pageable, hasNext);
    }

    private CdrDTO mapTupleToCdrDTO(Tuple tuple) {
        return CdrDTO.builder()
                .sentTime(DateTimeUtil.toUtcString(tuple.get("sent_time", Timestamp.class)))
                .createDateTimestamp(timestampToMillis(tuple.get("sent_time", Timestamp.class)))
                .senderId(tuple.get("sender_id", String.class))
                .receiver(tuple.get(RECEIVER, String.class))
                .destination(tuple.get(DESTINATION, String.class))
                .account(tuple.get(ACCOUNT, String.class))
                .statusTime(DateTimeUtil.toUtcString(tuple.get("status_time", Timestamp.class)))
                .lastStatusTimestamp(timestampToMillis(tuple.get("status_time", Timestamp.class)))
                .status(tuple.get("status", String.class))
                .statusDetails(tuple.get("status_details", String.class))
                .build();
    }

    private static Long timestampToMillis(Timestamp timestamp) {
        return timestamp.getTime();
    }

    private String constructSortedQuery(String baseQuery, Sort sort) {
        if (sort.isUnsorted()) {
            return baseQuery;
        }

        StringBuilder sortedQuery = new StringBuilder(baseQuery);
        sortedQuery.append(" ORDER BY ");

        String sortingClause = sort.stream()
                .map(order -> {
                    String property = mapSortProperty(order.getProperty());
                    return property + " " + order.getDirection();
                })
                .collect(Collectors.joining(", "));

        sortedQuery.append(sortingClause);
        return sortedQuery.toString();
    }

    private String mapSortProperty(String property) {
        return switch (property) {
            case "creationDate" -> "sent_time";
            case "sender" -> "sender_id";
            case RECEIVER -> RECEIVER;
            case DESTINATION -> DESTINATION;
            case ACCOUNT -> ACCOUNT;
            case "rate" -> "rate";
            case "lastStatusTime" -> "status_time";
            case "lastStatus" -> "status";
            case "statusDetails" -> "status_details";
            default -> throw new IllegalArgumentException("Unknown sort property: " + property);
        };
    }
}
