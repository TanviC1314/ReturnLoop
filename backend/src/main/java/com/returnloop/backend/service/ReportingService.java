package com.returnloop.backend.service;

import com.returnloop.backend.dto.ReportSummaryResponse;
import com.returnloop.backend.repository.ReturnRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private final ReturnRepository returnRepository;

    public ReportingService(ReturnRepository returnRepository) {
        this.returnRepository = returnRepository;
    }

    public ReportSummaryResponse summary() {
        return new ReportSummaryResponse(
                returnRepository.count(),
                returnRepository.sumRequestedRefundEur(),
                returnRepository.sumRecoveryValueEur(),
                toMap(returnRepository.countGroupedByReason()),
                toMap(returnRepository.countGroupedByStatus()),
                toMap(returnRepository.countGroupedByApprovedRoute()),
                toMap(returnRepository.countGroupedByApprovalStatus()));
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (Long) row[1]);
        }
        return result;
    }
}
