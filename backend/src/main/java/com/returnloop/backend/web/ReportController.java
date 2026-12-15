package com.returnloop.backend.web;

import com.returnloop.backend.dto.ReportSummaryResponse;
import com.returnloop.backend.service.ReportingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportingService reportingService;

    public ReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/summary")
    public ReportSummaryResponse summary() {
        return reportingService.summary();
    }
}
