package com.returnloop.backend.service;

import com.returnloop.backend.domain.InvalidVocabularyException;
import com.returnloop.backend.domain.NotFoundException;
import com.returnloop.backend.domain.Product;
import com.returnloop.backend.domain.ReturnRecord;
import com.returnloop.backend.domain.ReturnVocabulary;
import com.returnloop.backend.dto.CreateReturnRequest;
import com.returnloop.backend.dto.DispositionRequest;
import com.returnloop.backend.dto.ReturnResponse;
import com.returnloop.backend.repository.ReturnFilter;
import com.returnloop.backend.repository.ReturnRepository;
import com.returnloop.backend.repository.ReturnSpecifications;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ReturnService {

    private final ReturnRepository returnRepository;
    private final ProductService productService;

    public ReturnService(ReturnRepository returnRepository, ProductService productService) {
        this.returnRepository = returnRepository;
        this.productService = productService;
    }

    @Transactional
    public ReturnResponse create(CreateReturnRequest request) {
        requireValid(ReturnVocabulary.RETURN_REASONS, request.returnReason(), "returnReason");
        requireValid(ReturnVocabulary.SALES_CHANNELS, request.salesChannel(), "salesChannel");
        requireValid(ReturnVocabulary.CONDITION_GRADES, request.conditionGrade(), "conditionGrade");
        requireValid(ReturnVocabulary.PACKAGING_CONDITIONS, request.packagingCondition(), "packagingCondition");
        requireValid(ReturnVocabulary.FUNCTIONAL_TESTS, request.functionalTest(), "functionalTest");
        requireValid(ReturnVocabulary.DISPOSITION_ROUTES, request.recommendedRoute(), "recommendedRoute");

        Product product = productService.findEntityByCode(request.productCode());
        String returnCode = nextReturnCode();

        ReturnRecord record = new ReturnRecord(
                returnCode,
                request.orderCode(),
                request.customerCode(),
                product,
                request.quantity(),
                request.returnReason(),
                request.salesChannel(),
                request.requestDate(),
                null,
                ReturnVocabulary.INITIAL_RETURN_STATUS,
                request.requestedRefundEur(),
                request.currency(),
                request.conditionGrade(),
                request.packagingCondition(),
                request.functionalTest(),
                request.recommendedRoute(),
                null,
                ReturnVocabulary.INITIAL_APPROVAL_STATUS,
                null);

        return ReturnResponse.from(returnRepository.save(record));
    }

    public Page<ReturnResponse> list(ReturnFilter filter, Pageable pageable) {
        return returnRepository.findAll(ReturnSpecifications.withFilters(filter), pageable)
                .map(ReturnResponse::from);
    }

    /** Writes every return matching {@code filter} as CSV, most recent request date first. */
    public void exportCsv(ReturnFilter filter, Writer writer) throws IOException {
        List<ReturnRecord> records = returnRepository.findAll(ReturnSpecifications.withFilters(filter),
                Sort.by(Sort.Direction.DESC, "requestDate"));

        try (CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.builder().setHeader(
                "return_code", "order_code", "customer_code", "product_code", "product_name", "quantity",
                "return_reason", "sales_channel", "request_date", "received_date", "return_status",
                "requested_refund_eur", "currency", "condition_grade", "packaging_condition", "functional_test",
                "recommended_route", "approved_route", "approval_status", "recovery_value_eur",
                "review_notes").build())) {
            for (ReturnRecord r : records) {
                csv.printRecord(
                        r.getReturnCode(), r.getOrderCode(), r.getCustomerCode(), r.getProduct().getProductCode(),
                        r.getProduct().getName(), r.getQuantity(), r.getReturnReason(), r.getSalesChannel(),
                        r.getRequestDate(), r.getReceivedDate(), r.getReturnStatus(), r.getRequestedRefundEur(),
                        r.getCurrency(), r.getConditionGrade(), r.getPackagingCondition(), r.getFunctionalTest(),
                        r.getRecommendedRoute(), r.getApprovedRoute(), r.getApprovalStatus(),
                        r.getRecoveryValueEur(), r.getReviewNotes());
            }
        }
    }

    public ReturnResponse getByCode(String returnCode) {
        return ReturnResponse.from(findEntityByCode(returnCode));
    }

    @Transactional
    public ReturnResponse updateDisposition(String returnCode, DispositionRequest request) {
        requireValid(ReturnVocabulary.DISPOSITION_ROUTES, request.approvedRoute(), "approvedRoute");
        requireValid(ReturnVocabulary.APPROVAL_STATUSES, request.approvalStatus(), "approvalStatus");

        ReturnRecord record = findEntityByCode(returnCode);
        record.applyDisposition(request.approvedRoute(), request.approvalStatus(),
                request.recoveryValueEur(), request.receivedDate(), request.reviewNotes());
        return ReturnResponse.from(record);
    }

    /** All returns recorded against a product, most recent first. 404s if the product doesn't exist. */
    public List<ReturnResponse> listForProduct(String productCode) {
        Product product = productService.findEntityByCode(productCode);
        return returnRepository.findByProduct(product, Sort.by(Sort.Direction.DESC, "requestDate")).stream()
                .map(ReturnResponse::from)
                .toList();
    }

    private ReturnRecord findEntityByCode(String returnCode) {
        return returnRepository.findByReturnCode(returnCode)
                .orElseThrow(() -> new NotFoundException("No return found with code '" + returnCode + "'"));
    }

    private String nextReturnCode() {
        int next = returnRepository.findMaxReturnCodeSuffix() + 1;
        return "RET-%06d".formatted(next);
    }

    private void requireValid(Set<String> allowedValues, String value, String fieldName) {
        if (!ReturnVocabulary.contains(allowedValues, value)) {
            throw new InvalidVocabularyException(
                    "Invalid value '" + value + "' for '" + fieldName + "'. Allowed values: " + allowedValues);
        }
    }
}
