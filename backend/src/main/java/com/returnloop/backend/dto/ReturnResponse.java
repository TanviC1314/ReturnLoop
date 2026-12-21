package com.returnloop.backend.dto;

import com.returnloop.backend.domain.ReturnRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ReturnResponse(
        String returnCode,
        String orderCode,
        String customerCode,
        ProductResponse product,
        Integer quantity,
        String returnReason,
        String salesChannel,
        LocalDate requestDate,
        LocalDate receivedDate,
        String returnStatus,
        BigDecimal requestedRefundEur,
        String currency,
        String conditionGrade,
        String packagingCondition,
        String functionalTest,
        String recommendedRoute,
        String approvedRoute,
        String approvalStatus,
        BigDecimal recoveryValueEur,
        String reviewNotes,
        /** Days since request_date while still awaiting review; null once decided. */
        Long daysOpen,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReturnResponse from(ReturnRecord r) {
        boolean stillPending = "Pending".equalsIgnoreCase(r.getApprovalStatus());
        Long daysOpen = stillPending ? ChronoUnit.DAYS.between(r.getRequestDate(), LocalDate.now()) : null;

        return new ReturnResponse(
                r.getReturnCode(),
                r.getOrderCode(),
                r.getCustomerCode(),
                ProductResponse.from(r.getProduct()),
                r.getQuantity(),
                r.getReturnReason(),
                r.getSalesChannel(),
                r.getRequestDate(),
                r.getReceivedDate(),
                r.getReturnStatus(),
                r.getRequestedRefundEur(),
                r.getCurrency(),
                r.getConditionGrade(),
                r.getPackagingCondition(),
                r.getFunctionalTest(),
                r.getRecommendedRoute(),
                r.getApprovedRoute(),
                r.getApprovalStatus(),
                r.getRecoveryValueEur(),
                r.getReviewNotes(),
                daysOpen,
                r.getCreatedAt(),
                r.getUpdatedAt());
    }
}
