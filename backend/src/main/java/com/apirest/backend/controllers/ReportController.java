package com.apirest.backend.controllers;

import com.apirest.backend.dtos.requests.reports.DistributionByCategoryRequest;
import com.apirest.backend.dtos.requests.reports.MonthlySummaryRequest;
import com.apirest.backend.dtos.requests.reports.TrendRequest;
import com.apirest.backend.dtos.responses.reports.DistributionByCategoryResponse;
import com.apirest.backend.dtos.responses.reports.MonthlySummaryResponse;
import com.apirest.backend.dtos.responses.reports.TrendMonthResponse;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.services.IReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/report")
public class ReportController {

    private final IReportService reportService;

    public ReportController(IReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly-summary")
    public ResponseEntity<MonthlySummaryResponse> getMonthlySummary(@AuthenticationPrincipal UserModel user, @Valid @ModelAttribute MonthlySummaryRequest request) {
        MonthlySummaryResponse response = reportService.getMonthlySummary(user, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category-distribution")
    public ResponseEntity<DistributionByCategoryResponse> getDistributionByCategory(@AuthenticationPrincipal UserModel user, @Valid @ModelAttribute DistributionByCategoryRequest request) {
        DistributionByCategoryResponse response = reportService.getDistributionByCategory(user, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trend")
    public ResponseEntity<List<TrendMonthResponse>> getTrend(@AuthenticationPrincipal UserModel user, @Valid @ModelAttribute TrendRequest request) {
        List<TrendMonthResponse> response = reportService.getTrend(user, request);
        return ResponseEntity.ok(response);
    }
}
