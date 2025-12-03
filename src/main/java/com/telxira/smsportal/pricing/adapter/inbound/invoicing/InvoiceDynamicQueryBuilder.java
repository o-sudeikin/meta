package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceDynamicQueryBuilder {

    @PersistenceContext
    private EntityManager entityManager;

    public Page<Invoice> findAllWithFilter(Map<String, String> params, Pageable pageable,
                                           String businessAccountId) {
        params.remove("page");
        params.remove("size");
        params.remove("sort");

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Invoice> query = cb.createQuery(Invoice.class);
        Root<Invoice> root = query.from(Invoice.class);

        List<Predicate> predicates = new ArrayList<>();

        if (businessAccountId != null) {
            predicates.add(cb.equal(cb.lower(root.get("businessAccountId")), businessAccountId));
        }

        if (StringUtils.hasText(params.get("invoiceNumber"))) {
            predicates.add(cb.like(cb.lower(root.get("invoiceNumber")),
                    "%" + params.get("invoiceNumber") + "%"));
        }

        if (StringUtils.hasText(params.get("amount"))) {
            predicates.add(cb.like(cb.lower(root.get("amount")),
                    "%" + params.get("amount") + "%"));
        }

        if (StringUtils.hasText(params.get("status"))) {
            predicates.add(cb.like(cb.lower(root.get("status")),
                    "%" + params.get("status") + "%"));
        }

        if (StringUtils.hasText(params.get("customer"))) {
            predicates.add(cb.like(cb.lower(root.get("customerName")),
                    "%" + params.get("customer") + "%"));
        }
        addDateFilter(cb, root, predicates, params, "issueDate", "issueDateAfter", "issueDateBefore");
        addDateFilter(cb, root, predicates, params, "dueDate", "dueDateAfter", "dueDateBefore");
        addDateFilter(cb, root, predicates, params, "periodFrom", "periodFromAfter", "periodToBefore");

        if (StringUtils.hasText(params.get("deleted"))) {
            boolean deleted = Boolean.parseBoolean(params.get("deleted"));
            predicates.add(cb.equal(root.get("deleted"), deleted));
        } else {
            predicates.add(cb.equal(root.get("deleted"), false));
        }

        List<Order> orders = new ArrayList<>();
        for (Sort.Order sortOrder : pageable.getSort()) {
            String property = mapSortProperty(sortOrder.getProperty());
            if (sortOrder.isAscending()) {
                orders.add(cb.asc(root.get(property)));
            } else {
                orders.add(cb.desc(root.get(property)));
            }
        }

        if (!orders.isEmpty()) {
            query.orderBy(orders);
        }

        query.where(predicates.toArray(new Predicate[0]));

        TypedQuery<Invoice> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Invoice> resultList = typedQuery.getResultList();

        return new PageImpl<>(resultList, pageable, resultList.size());
    }

    private void addDateFilter(CriteriaBuilder cb, Root<Invoice> root, List<Predicate> predicates,
                               Map<String, String> params, String fieldName, String fromParam, String toParam) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (StringUtils.hasText(params.get(fieldName))) {
            try {
                LocalDate date = LocalDate.parse(params.get(fieldName), formatter);
                predicates.add(cb.equal(root.get(fieldName), date));
            } catch (DateTimeParseException e) {
                log.warn("Wrong correct type date {}: {}", fieldName, params.get(fieldName));
            }
        }

        if (StringUtils.hasText(params.get(fromParam))) {
            try {
                LocalDate dateFrom = LocalDate.parse(params.get(fromParam), formatter);
                predicates.add(cb.greaterThanOrEqualTo(root.get(fieldName), dateFrom));
            } catch (DateTimeParseException e) {
                log.warn("Wrong correct type date {}: {}", fromParam, params.get(fromParam));
            }
        }

        if (StringUtils.hasText(params.get(toParam))) {
            try {
                LocalDate dateTo = LocalDate.parse(params.get(toParam), formatter);
                predicates.add(cb.lessThanOrEqualTo(root.get(fieldName), dateTo));
            } catch (DateTimeParseException e) {
                log.warn("Wrong correct type date {}: {}", toParam, params.get(toParam));
            }
        }
    }

    private String mapSortProperty(String property) {
        return switch (property) {
            case "invoiceNumber" -> "invoiceNumber";
            case "amount" -> "amount";
            case "currency" -> "currency";
            case "status" -> "status";
            case "customerId" -> "customerId";
            case "customer" -> "customerName";
            case "customerName" -> "customerName";
            case "businessAccountId" -> "businessAccountId";
            case "issueDate" -> "issueDate";
            case "saleDate" -> "saleDate";
            case "dueDate" -> "dueDate";
            case "periodFrom" -> "periodFrom";
            case "periodTo" -> "periodTo";
            default -> {
                log.warn("Not unknown field: {}", property);
                yield "invoiceNumber";
            }
        };
    }

}
