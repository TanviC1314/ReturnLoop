package com.returnloop.backend.repository;

import com.returnloop.backend.domain.ReturnRecord;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Builds an optional, AND-combined filter for the returns list/export endpoints. */
public final class ReturnSpecifications {

    private ReturnSpecifications() {
    }

    public static Specification<ReturnRecord> withFilters(ReturnFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (hasText(filter.status())) {
                predicates.add(cb.equal(cb.lower(root.get("returnStatus")), filter.status().toLowerCase()));
            }
            if (hasText(filter.reason())) {
                predicates.add(cb.equal(cb.lower(root.get("returnReason")), filter.reason().toLowerCase()));
            }
            if (hasText(filter.approvedRoute())) {
                predicates.add(cb.equal(cb.lower(root.get("approvedRoute")), filter.approvedRoute().toLowerCase()));
            }
            if (hasText(filter.salesChannel())) {
                predicates.add(cb.equal(cb.lower(root.get("salesChannel")), filter.salesChannel().toLowerCase()));
            }
            if (hasText(filter.approvalStatus())) {
                predicates.add(cb.equal(cb.lower(root.get("approvalStatus")), filter.approvalStatus().toLowerCase()));
            }
            if (filter.requestDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("requestDate"), filter.requestDateFrom()));
            }
            if (filter.requestDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("requestDate"), filter.requestDateTo()));
            }
            if (hasText(filter.search())) {
                String pattern = "%" + filter.search().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("returnCode")), pattern),
                        cb.like(cb.lower(root.get("orderCode")), pattern),
                        cb.like(cb.lower(root.get("customerCode")), pattern)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
