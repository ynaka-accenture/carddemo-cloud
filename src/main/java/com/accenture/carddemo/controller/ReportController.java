package com.accenture.carddemo.controller;

import com.accenture.carddemo.service.ReportService;
import com.accenture.carddemo.service.ReportService.TransactionReport;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@Tag(name = "Report", description = "Transaction report (CORPT00C / CBTRN03C)")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/transactions")
    public TransactionReport transactions(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return reportService.byProcessingDate(from, to);
    }
}
