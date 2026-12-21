package com.returnloop.backend.service;

import com.returnloop.backend.domain.InvalidVocabularyException;
import com.returnloop.backend.domain.NotFoundException;
import com.returnloop.backend.domain.Product;
import com.returnloop.backend.domain.ReturnRecord;
import com.returnloop.backend.dto.CreateReturnRequest;
import com.returnloop.backend.dto.DispositionRequest;
import com.returnloop.backend.dto.ReturnResponse;
import com.returnloop.backend.repository.ReturnRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReturnServiceTest {

    @Mock
    private ReturnRepository returnRepository;

    @Mock
    private ProductService productService;

    private ReturnService returnService;
    private Product product;

    @BeforeEach
    void setUp() {
        returnService = new ReturnService(returnRepository, productService);
        product = new Product("PRD-00001", "SKU-00001", "Test Product", "Electronics", "Acme",
                "SUP-001", new BigDecimal("10.00"), new BigDecimal("20.00"));
    }

    private CreateReturnRequest validRequest() {
        return new CreateReturnRequest(
                "PRD-00001", "ORD-000001", "CUS-00001", 1,
                "Faulty Product", "Online", LocalDate.of(2026, 1, 1),
                new BigDecimal("20.00"), "EUR",
                "Good", "Intact", "Pass", "Resale");
    }

    @Test
    void createGeneratesNextReturnCodeFromExistingMaxSuffix() {
        when(productService.findEntityByCode("PRD-00001")).thenReturn(product);
        when(returnRepository.findMaxReturnCodeSuffix()).thenReturn(650);
        when(returnRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ReturnResponse response = returnService.create(validRequest());

        assertThat(response.returnCode()).isEqualTo("RET-000651");
        assertThat(response.returnStatus()).isEqualTo("Requested");
        assertThat(response.approvalStatus()).isEqualTo("Pending");
        assertThat(response.approvedRoute()).isNull();
    }

    @Test
    void createRejectsUnknownReturnReason() {
        CreateReturnRequest invalid = new CreateReturnRequest(
                "PRD-00001", "ORD-000001", "CUS-00001", 1,
                "Not A Real Reason", "Online", LocalDate.of(2026, 1, 1),
                new BigDecimal("20.00"), "EUR",
                "Good", "Intact", "Pass", "Resale");

        assertThatThrownBy(() -> returnService.create(invalid))
                .isInstanceOf(InvalidVocabularyException.class)
                .hasMessageContaining("returnReason");
    }

    @Test
    void updateDispositionAppliesApprovedRouteAndRecoveryValue() {
        ReturnRecord record = new ReturnRecord("RET-000001", "ORD-000001", "CUS-00001", product, 1,
                "Faulty Product", "Online", LocalDate.of(2026, 1, 1), null,
                "Requested", new BigDecimal("20.00"), "EUR", "Good", "Intact", "Pass",
                "Resale", null, "Pending", null);
        when(returnRepository.findByReturnCode("RET-000001")).thenReturn(Optional.of(record));

        DispositionRequest disposition = new DispositionRequest("Resale", "Approved",
                new BigDecimal("15.50"), LocalDate.of(2026, 1, 5), "Checked, fit for resale.");

        ReturnResponse response = returnService.updateDisposition("RET-000001", disposition);

        assertThat(response.approvedRoute()).isEqualTo("Resale");
        assertThat(response.approvalStatus()).isEqualTo("Approved");
        assertThat(response.recoveryValueEur()).isEqualByComparingTo("15.50");
        assertThat(response.receivedDate()).isEqualTo(LocalDate.of(2026, 1, 5));
        assertThat(response.reviewNotes()).isEqualTo("Checked, fit for resale.");
        assertThat(response.daysOpen()).isNull();
    }

    @Test
    void getByCodeThrowsNotFoundForUnknownCode() {
        when(returnRepository.findByReturnCode("RET-999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> returnService.getByCode("RET-999999"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listForProductReturnsEntriesForThatProductOnly() {
        ReturnRecord record = new ReturnRecord("RET-000001", "ORD-000001", "CUS-00001", product, 1,
                "Faulty Product", "Online", LocalDate.of(2026, 1, 1), null,
                "Requested", new BigDecimal("20.00"), "EUR", "Good", "Intact", "Pass",
                "Resale", null, "Pending", null);
        when(productService.findEntityByCode("PRD-00001")).thenReturn(product);
        when(returnRepository.findByProduct(eq(product), any())).thenReturn(java.util.List.of(record));

        var results = returnService.listForProduct("PRD-00001");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).returnCode()).isEqualTo("RET-000001");
    }
}
