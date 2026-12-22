package com.returnloop.backend.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ReportSummaryResponse(
        long totalReturns,
        long totalUnitsReturned,
        BigDecimal totalRequestedRefundEur,
        BigDecimal totalRecoveryValueEur,
        Map<String, Long> returnsByReason,
        Map<String, Long> returnsByStatus,
        Map<String, Long> returnsByApprovedRoute,
        Map<String, Long> returnsByApprovalStatus,
        Map<String, Long> returnsBySalesChannel,
        /** Returns still awaiting review, requested 7+ days ago. */
        long pendingOver7Days
) {
}
