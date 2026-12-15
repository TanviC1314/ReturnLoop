package com.returnloop.backend.service;

import com.returnloop.backend.dto.ReportSummaryResponse;
import com.returnloop.backend.repository.ReturnRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportingServiceTest {

    @Mock
    private ReturnRepository returnRepository;

    private ReportingService reportingService;

    @BeforeEach
    void setUp() {
        reportingService = new ReportingService(returnRepository);
    }

    @Test
    void summaryMapsRepositoryAggregatesToCountMaps() {
        when(returnRepository.count()).thenReturn(2L);
        when(returnRepository.sumRequestedRefundEur()).thenReturn(new BigDecimal("50.00"));
        when(returnRepository.sumRecoveryValueEur()).thenReturn(new BigDecimal("30.00"));
        when(returnRepository.countGroupedByReason()).thenReturn(
                List.<Object[]>of(new Object[]{"Faulty Product", 2L}));
        when(returnRepository.countGroupedByStatus()).thenReturn(
                List.<Object[]>of(new Object[]{"Requested", 2L}));
        when(returnRepository.countGroupedByApprovedRoute()).thenReturn(
                List.<Object[]>of(new Object[]{"Resale", 1L}));
        when(returnRepository.countGroupedByApprovalStatus()).thenReturn(
                List.<Object[]>of(new Object[]{"Pending", 2L}));

        ReportSummaryResponse summary = reportingService.summary();

        assertThat(summary.totalReturns()).isEqualTo(2L);
        assertThat(summary.totalRequestedRefundEur()).isEqualByComparingTo("50.00");
        assertThat(summary.totalRecoveryValueEur()).isEqualByComparingTo("30.00");
        assertThat(summary.returnsByReason()).containsEntry("Faulty Product", 2L);
        assertThat(summary.returnsByStatus()).containsEntry("Requested", 2L);
        assertThat(summary.returnsByApprovedRoute()).containsEntry("Resale", 1L);
        assertThat(summary.returnsByApprovalStatus()).containsEntry("Pending", 2L);
    }
}
