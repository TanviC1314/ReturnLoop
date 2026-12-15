package com.returnloop.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_code", nullable = false, unique = true, length = 20)
    private String productCode;

    @Column(nullable = false, unique = true, length = 20)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, length = 100)
    private String brand;

    @Column(name = "supplier_code", nullable = false, length = 20)
    private String supplierCode;

    @Column(name = "unit_cost_eur", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitCostEur;

    @Column(name = "retail_price_eur", nullable = false, precision = 10, scale = 2)
    private BigDecimal retailPriceEur;

    protected Product() {
        // for JPA
    }

    public Product(String productCode, String sku, String name, String category, String brand,
                    String supplierCode, BigDecimal unitCostEur, BigDecimal retailPriceEur) {
        this.productCode = productCode;
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.brand = brand;
        this.supplierCode = supplierCode;
        this.unitCostEur = unitCostEur;
        this.retailPriceEur = retailPriceEur;
    }

    public Long getId() {
        return id;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getBrand() {
        return brand;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public BigDecimal getUnitCostEur() {
        return unitCostEur;
    }

    public BigDecimal getRetailPriceEur() {
        return retailPriceEur;
    }
}
