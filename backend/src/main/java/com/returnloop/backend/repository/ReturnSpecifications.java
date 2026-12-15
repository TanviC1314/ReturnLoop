package com.returnloop.backend.repository;

import com.returnloop.backend.domain.ReturnRecord;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Builds an optional, AND-combined filter for the returns list endpoint. */
public final class ReturnSpecifications {

    private ReturnSpecifications() {
    }

    public static Specification<ReturnRecord> withFilters(String status, String reason, String approvedRoute) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("returnStatus")), status.toLowerCase()));
            }
            if (reason != null && !reason.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("returnReason")), reason.toLowerCase()));
            }
            if (approvedRoute != null && !approvedRoute.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("approvedRoute")), approvedRoute.toLowerCase()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
