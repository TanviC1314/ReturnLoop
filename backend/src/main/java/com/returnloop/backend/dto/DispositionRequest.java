package com.returnloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Review outcome for a return: the disposition decision. */
public record DispositionRequest(
        @NotBlank String approvedRoute,
        @NotBlank String approvalStatus,
        @PositiveOrZero BigDecimal recoveryValueEur,
        LocalDate receivedDate,
        @Size(max = 2000) String reviewNotes
) {
}
