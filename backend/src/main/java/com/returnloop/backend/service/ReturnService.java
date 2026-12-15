package com.returnloop.backend.service;

import com.returnloop.backend.domain.InvalidVocabularyException;
import com.returnloop.backend.domain.NotFoundException;
import com.returnloop.backend.domain.Product;
import com.returnloop.backend.domain.ReturnRecord;
import com.returnloop.backend.domain.ReturnVocabulary;
import com.returnloop.backend.dto.CreateReturnRequest;
import com.returnloop.backend.dto.DispositionRequest;
import com.returnloop.backend.dto.ReturnResponse;
import com.returnloop.backend.repository.ReturnRepository;
import com.returnloop.backend.repository.ReturnSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public Page<ReturnResponse> list(String status, String reason, String approvedRoute, Pageable pageable) {
        return returnRepository.findAll(ReturnSpecifications.withFilters(status, reason, approvedRoute), pageable)
                .map(ReturnResponse::from);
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
                request.recoveryValueEur(), request.receivedDate());
        return ReturnResponse.from(record);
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
