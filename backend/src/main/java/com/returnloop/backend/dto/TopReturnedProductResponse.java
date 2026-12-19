package com.returnloop.backend.dto;

import java.math.BigDecimal;

public record TopReturnedProductResponse(
        String productCode,
        String productName,
        long returnCount,
        BigDecimal totalRecoveryValueEur
) {
}
