package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.expose.MessageSearchCriteria;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.NONE)
public class JpaWhatsAppMessageSpecificationsBuilder {

    public static Specification<MetaMessage> findMessagesByExternalIdsSpecification(UUID accountExternalId, UUID targetExternalId, MessageSearchCriteria criteria) {

        List<Specification<MetaMessage>> specifications = new ArrayList<>();

        specifications.add(hasAccountExternalId(accountExternalId));
        specifications.add(hasTargetExternalId(targetExternalId));
        specifications.add(isNonCampaignMessage());

        if (criteria.from() != null) {
            specifications.add(createdAfter(criteria.from()));
        }

        if (criteria.to() != null) {
            specifications.add(createdBefore(criteria.to()));
        }

        return Specification.allOf(specifications);
    }

    private static Specification<MetaMessage> hasAccountExternalId(UUID accountExternalId) {
        return (message, query, criteriaBuilder) -> criteriaBuilder.equal(message.get("target").get("phoneNumber").get("externalId"), accountExternalId);
    }

    private static Specification<MetaMessage> hasTargetExternalId(UUID targetExternalId) {
        return (message, query, criteriaBuilder) -> criteriaBuilder.equal(message.get("target").get("externalId"), targetExternalId);
    }

    private static Specification<MetaMessage> createdAfter(Instant from) {
        return (message, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(message.get("createdAt"), from);
    }

    private static Specification<MetaMessage> createdBefore(Instant to) {
        return (message, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(message.get("createdAt"), to);
    }

    private static Specification<MetaMessage> isNonCampaignMessage() {
        return (message, query, criteriaBuilder) -> criteriaBuilder.isNull(message.get("campaignId"));
    }
}
