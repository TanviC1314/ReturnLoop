package com.returnloop.backend.dto;

import com.returnloop.backend.domain.Product;

import java.math.BigDecimal;

public record ProductResponse(
        String productCode,
        String sku,
        String name,
        String category,
        String brand,
        String supplierCode,
        BigDecimal unitCostEur,
        BigDecimal retailPriceEur
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getProductCode(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getBrand(),
                product.getSupplierCode(),
                product.getUnitCostEur(),
                product.getRetailPriceEur());
    }
}
