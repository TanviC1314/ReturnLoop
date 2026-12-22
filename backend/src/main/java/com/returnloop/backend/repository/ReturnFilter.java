package com.returnloop.backend.repository;

import java.time.LocalDate;

/**
 * Optional criteria for the returns list/export endpoints. Every field is
 * nullable/blank-safe; {@link ReturnSpecifications#withFilters} only applies
 * the ones that are set.
 */
public record ReturnFilter(
        String status,
        String reason,
        String approvedRoute,
        String salesChannel,
        String approvalStatus,
        String search,
        LocalDate requestDateFrom,
        LocalDate requestDateTo
) {
}
