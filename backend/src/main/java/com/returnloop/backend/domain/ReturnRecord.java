package com.returnloop.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * A single returned item, from intake through disposition. {@code
 * recommendedRoute} is set at intake; {@code approvedRoute}, {@code
 * approvalStatus} and {@code recoveryValueEur} are set (or revised) during
 * the review/disposition step. See docs/architecture.md.
 */
@Entity
@Table(name = "returns")
public class ReturnRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "return_code", nullable = false, unique = true, length = 20)
    private String returnCode;

    @Column(name = "order_code", nullable = false, length = 20)
    private String orderCode;

    @Column(name = "customer_code", nullable = false, length = 20)
    private String customerCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "return_reason", nullable = false, length = 50)
    private String returnReason;

    @Column(name = "sales_channel", nullable = false, length = 50)
    private String salesChannel;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "received_date")
    private LocalDate receivedDate;

    @Column(name = "return_status", nullable = false, length = 50)
    private String returnStatus;

    @Column(name = "requested_refund_eur", nullable = false, precision = 10, scale = 2)
    private BigDecimal requestedRefundEur;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "condition_grade", nullable = false, length = 50)
    private String conditionGrade;

    @Column(name = "packaging_condition", nullable = false, length = 50)
    private String packagingCondition;

    @Column(name = "functional_test", nullable = false, length = 50)
    private String functionalTest;

    @Column(name = "recommended_route", nullable = false, length = 50)
    private String recommendedRoute;

    @Column(name = "approved_route", length = 50)
    private String approvedRoute;

    @Column(name = "approval_status", nullable = false, length = 50)
    private String approvalStatus;

    @Column(name = "recovery_value_eur", precision = 10, scale = 2)
    private BigDecimal recoveryValueEur;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ReturnRecord() {
        // for JPA
    }

    public ReturnRecord(String returnCode, String orderCode, String customerCode, Product product,
                         Integer quantity, String returnReason, String salesChannel, LocalDate requestDate,
                         LocalDate receivedDate, String returnStatus, BigDecimal requestedRefundEur,
                         String currency, String conditionGrade, String packagingCondition,
                         String functionalTest, String recommendedRoute, String approvedRoute,
                         String approvalStatus, BigDecimal recoveryValueEur) {
        this.returnCode = returnCode;
        this.orderCode = orderCode;
        this.customerCode = customerCode;
        this.product = product;
        this.quantity = quantity;
        this.returnReason = returnReason;
        this.salesChannel = salesChannel;
        this.requestDate = requestDate;
        this.receivedDate = receivedDate;
        this.returnStatus = returnStatus;
        this.requestedRefundEur = requestedRefundEur;
        this.currency = currency;
        this.conditionGrade = conditionGrade;
        this.packagingCondition = packagingCondition;
        this.functionalTest = functionalTest;
        this.recommendedRoute = recommendedRoute;
        this.approvedRoute = approvedRoute;
        this.approvalStatus = approvalStatus;
        this.recoveryValueEur = recoveryValueEur;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void applyDisposition(String approvedRoute, String approvalStatus, BigDecimal recoveryValueEur,
                                  LocalDate receivedDate, String reviewNotes) {
        this.approvedRoute = approvedRoute;
        this.approvalStatus = approvalStatus;
        if (recoveryValueEur != null) {
            this.recoveryValueEur = recoveryValueEur;
        }
        if (receivedDate != null) {
            this.receivedDate = receivedDate;
        }
        if (reviewNotes != null) {
            this.reviewNotes = reviewNotes;
        }
    }

    public Long getId() {
        return id;
    }

    public String getReturnCode() {
        return returnCode;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public Product getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public String getSalesChannel() {
        return salesChannel;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public BigDecimal getRequestedRefundEur() {
        return requestedRefundEur;
    }

    public String getCurrency() {
        return currency;
    }

    public String getConditionGrade() {
        return conditionGrade;
    }

    public String getPackagingCondition() {
        return packagingCondition;
    }

    public String getFunctionalTest() {
        return functionalTest;
    }

    public String getRecommendedRoute() {
        return recommendedRoute;
    }

    public String getApprovedRoute() {
        return approvedRoute;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public BigDecimal getRecoveryValueEur() {
        return recoveryValueEur;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
