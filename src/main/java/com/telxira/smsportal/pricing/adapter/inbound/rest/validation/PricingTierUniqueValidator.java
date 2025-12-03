package com.telxira.smsportal.pricing.adapter.inbound.rest.validation;

import com.telxira.smsportal.pricing.adapter.inbound.rest.PricingTierRequest;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PricingTierUniqueValidator implements ConstraintValidator<PricingTierUniquePerCategory, Map<PricingTierCategory,
        List<PricingTierRequest>>> {
    @Override
    public boolean isValid(Map<PricingTierCategory, List<PricingTierRequest>> value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<PricingTierCategory, List<PricingTierRequest>> entry : value.entrySet()) {
            Set<String> buffer = new HashSet<>();
            List<String> duplicates = entry.getValue().stream()
                    .map(PricingTierRequest::name)
                    .filter(e -> !buffer.add(e))
                    .toList();
            if (!duplicates.isEmpty()) {
                sb.append(entry.getKey().name()).append(" contains duplicates: ").append(duplicates);
            }
        }

        if (!sb.isEmpty()) {
            context.buildConstraintViolationWithTemplate(sb.toString()).addConstraintViolation();
            return false;
        }
        return true;
    }
}
