package com.returnloop.backend.web;

import com.returnloop.backend.dto.CreateReturnRequest;
import com.returnloop.backend.dto.DispositionRequest;
import com.returnloop.backend.dto.ReturnResponse;
import com.returnloop.backend.repository.ReturnFilter;
import com.returnloop.backend.service.ReturnService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/returns")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    public ResponseEntity<ReturnResponse> create(@Valid @RequestBody CreateReturnRequest request) {
        ReturnResponse created = returnService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{returnCode}")
                .buildAndExpand(created.returnCode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public Page<ReturnResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String approvedRoute,
            @RequestParam(required = false) String salesChannel,
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requestDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requestDateTo,
            @PageableDefault(size = 20, sort = "requestDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return returnService.list(new ReturnFilter(status, reason, approvedRoute, salesChannel, approvalStatus,
                search, requestDateFrom, requestDateTo), pageable);
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public void export(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String approvedRoute,
            @RequestParam(required = false) String salesChannel,
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requestDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requestDateTo,
            HttpServletResponse response) throws IOException {
        response.setHeader("Content-Disposition", "attachment; filename=\"returnloop-returns-export.csv\"");
        returnService.exportCsv(new ReturnFilter(status, reason, approvedRoute, salesChannel, approvalStatus,
                search, requestDateFrom, requestDateTo), response.getWriter());
    }

    @GetMapping("/{returnCode}")
    public ReturnResponse getByCode(@PathVariable String returnCode) {
        return returnService.getByCode(returnCode);
    }

    @PatchMapping("/{returnCode}/disposition")
    public ReturnResponse updateDisposition(@PathVariable String returnCode,
                                             @Valid @RequestBody DispositionRequest request) {
        return returnService.updateDisposition(returnCode, request);
    }
}
