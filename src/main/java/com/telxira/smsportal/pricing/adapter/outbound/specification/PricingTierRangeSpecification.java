package com.telxira.smsportal.pricing.adapter.outbound.specification;

import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@UtilityClass
public class PricingTierRangeSpecification {

    public static Specification<PricingTierRange> byValidDateBetweenAndCountries(Set<Integer> callingCodes, LocalDate validFrom,
                                                                                 LocalDate validTo) {
        return (root, query, criteriaBuilder) -> {
            List<Specification<PricingTierRange>> specifications = new ArrayList<>();

            if (validFrom != null) {
                specifications.add((r, q, cb) ->
                        cb.greaterThanOrEqualTo(r.get("schedule").get("validFrom"), validFrom));
            }

            if (validTo != null) {
                specifications.add((r, q, cb) ->
                        cb.lessThanOrEqualTo(r.get("schedule").get("validTo"), validTo));
            }

            if (callingCodes != null && !callingCodes.isEmpty()) {
                specifications.add((r, q, cb) ->
                        r.get("country").get("callingCode").in(callingCodes));
            }

            return Specification.allOf(specifications).toPredicate(root, query, criteriaBuilder);
        };
    }

    public static Specification<PricingTierRange> byValidDateAndCountries(Set<Integer> callingCodes, LocalDate validFrom,
                                                                                 LocalDate validTo) {
        return (root, query, criteriaBuilder) -> {
            List<Specification<PricingTierRange>> specifications = new ArrayList<>();

            if (validFrom != null) {
                specifications.add((r, q, cb) ->
                        cb.equal(r.get("schedule").get("validFrom"), validFrom));
            }

            if (validTo != null) {
                specifications.add((r, q, cb) ->
                        cb.equal(r.get("schedule").get("validTo"), validTo));
            }

            if (callingCodes != null && !callingCodes.isEmpty()) {
                specifications.add((r, q, cb) ->
                        r.get("country").get("callingCode").in(callingCodes));
            }

            return Specification.allOf(specifications).toPredicate(root, query, criteriaBuilder);
        };
    }
}
