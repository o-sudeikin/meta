package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;
import java.util.UUID;

@UtilityClass
class JpaMetaMessageLastFetchTimeSpecifications {

    static Specification<MetaMessageLastFetchTime> byAccountIdIn(Set<UUID> accountIds) {
        return (root, query, criteriaBuilder) -> root.get("accountId").in(accountIds);
    }

    static Specification<MetaMessageLastFetchTime> withAtLeastOneUnreadMessage() {
        return (root, query, criteriaBuilder) -> {
            var subquery = query.subquery(MetaMessage.class);
            var subRoot = subquery.from(MetaMessage.class);

            var hasTargetExternalId = criteriaBuilder
                    .equal(subRoot.get("target").get("externalId"), root.get("targetId"));
            var isIncomingMessage = criteriaBuilder
                    .equal(subRoot.get("direction"), MessageDirection.INCOMING);
            var createdAfter = criteriaBuilder
                    .greaterThan(subRoot.get("createdAt"), root.get("lastFetchTime"));

            subquery.select(subRoot).where(hasTargetExternalId, isIncomingMessage, createdAfter);
            return criteriaBuilder.exists(subquery);
        };
    }
}
