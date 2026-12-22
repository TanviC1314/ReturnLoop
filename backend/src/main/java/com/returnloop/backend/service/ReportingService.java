package com.returnloop.backend.service;

import com.returnloop.backend.dto.ReportSummaryResponse;
import com.returnloop.backend.dto.TopReturnedProductResponse;
import com.returnloop.backend.repository.ReturnRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.returnloop.backend.domain.ReturnVocabulary.PENDING_AGING_THRESHOLD_DAYS;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private final ReturnRepository returnRepository;

    public ReportingService(ReturnRepository returnRepository) {
        this.returnRepository = returnRepository;
    }

    public ReportSummaryResponse summary() {
        LocalDate cutoff = LocalDate.now().minusDays(PENDING_AGING_THRESHOLD_DAYS);
        return new ReportSummaryResponse(
                returnRepository.count(),
                returnRepository.sumQuantity(),
                returnRepository.sumRequestedRefundEur(),
                returnRepository.sumRecoveryValueEur(),
                toMap(returnRepository.countGroupedByReason()),
                toMap(returnRepository.countGroupedByStatus()),
                toMap(returnRepository.countGroupedByApprovedRoute()),
                toMap(returnRepository.countGroupedByApprovalStatus()),
                toMap(returnRepository.countGroupedBySalesChannel()),
                returnRepository.countPendingRequestedBeforeOrOn(cutoff));
    }

    public List<TopReturnedProductResponse> topReturnedProducts(int limit) {
        return returnRepository.topReturnedProducts(PageRequest.of(0, limit)).stream()
                .map(row -> new TopReturnedProductResponse(
                        (String) row[0], (String) row[1], (Long) row[2], (BigDecimal) row[3]))
                .toList();
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (Long) row[1]);
        }
        return result;
    }
}
