package com.returnloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Intake of a newly returned item. Review/disposition fields are set separately. */
public record CreateReturnRequest(
        @NotBlank String productCode,
        @NotBlank String orderCode,
        @NotBlank String customerCode,
        @NotNull @Positive Integer quantity,
        @NotBlank String returnReason,
        @NotBlank String salesChannel,
        @NotNull LocalDate requestDate,
        @NotNull @PositiveOrZero BigDecimal requestedRefundEur,
        @NotBlank String currency,
        @NotBlank String conditionGrade,
        @NotBlank String packagingCondition,
        @NotBlank String functionalTest,
        @NotBlank String recommendedRoute
) {
}
