package com.returnloop.backend.repository;

import com.returnloop.backend.domain.Product;
import com.returnloop.backend.domain.ReturnRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReturnRepository extends JpaRepository<ReturnRecord, Long>,
        JpaSpecificationExecutor<ReturnRecord> {

    Optional<ReturnRecord> findByReturnCode(String returnCode);

    List<ReturnRecord> findByProduct(Product product, Sort sort);

    @Query(value = "SELECT COALESCE(MAX(CAST(SUBSTRING(return_code, 5) AS INTEGER)), 0) FROM returns",
            nativeQuery = true)
    int findMaxReturnCodeSuffix();

    @Query("SELECT r.returnReason, COUNT(r) FROM ReturnRecord r GROUP BY r.returnReason")
    List<Object[]> countGroupedByReason();

    @Query("SELECT r.returnStatus, COUNT(r) FROM ReturnRecord r GROUP BY r.returnStatus")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT r.salesChannel, COUNT(r) FROM ReturnRecord r GROUP BY r.salesChannel")
    List<Object[]> countGroupedBySalesChannel();

    @Query("SELECT r.approvedRoute, COUNT(r) FROM ReturnRecord r WHERE r.approvedRoute IS NOT NULL "
            + "GROUP BY r.approvedRoute")
    List<Object[]> countGroupedByApprovedRoute();

    @Query("SELECT r.approvalStatus, COUNT(r) FROM ReturnRecord r GROUP BY r.approvalStatus")
    List<Object[]> countGroupedByApprovalStatus();

    @Query("SELECT COALESCE(SUM(r.requestedRefundEur), 0) FROM ReturnRecord r")
    BigDecimal sumRequestedRefundEur();

    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM ReturnRecord r")
    long sumQuantity();

    @Query("SELECT COALESCE(SUM(r.recoveryValueEur), 0) FROM ReturnRecord r WHERE r.recoveryValueEur IS NOT NULL")
    BigDecimal sumRecoveryValueEur();

    @Query("SELECT r.product.productCode, r.product.name, COUNT(r), "
            + "COALESCE(SUM(r.recoveryValueEur), 0) "
            + "FROM ReturnRecord r GROUP BY r.product.productCode, r.product.name ORDER BY COUNT(r) DESC")
    List<Object[]> topReturnedProducts(Pageable pageable);

    @Query("SELECT COUNT(r) FROM ReturnRecord r WHERE r.approvalStatus = 'Pending' AND r.requestDate <= :cutoff")
    long countPendingRequestedBeforeOrOn(LocalDate cutoff);
}
