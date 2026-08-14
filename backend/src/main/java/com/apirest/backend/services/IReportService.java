package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.reports.DistributionByCategoryRequest;
import com.apirest.backend.dtos.requests.reports.MonthlySummaryRequest;
import com.apirest.backend.dtos.requests.reports.TrendRequest;
import com.apirest.backend.dtos.responses.reports.DistributionByCategoryResponse;
import com.apirest.backend.dtos.responses.reports.MonthlySummaryResponse;
import com.apirest.backend.dtos.responses.reports.TrendMonthResponse;
import com.apirest.backend.models.UserModel;

import java.util.List;

public interface IReportService {
    MonthlySummaryResponse getMonthlySummary(UserModel user, MonthlySummaryRequest request);
    DistributionByCategoryResponse getDistributionByCategory(UserModel user, DistributionByCategoryRequest request);
    List<TrendMonthResponse> getTrend(UserModel user, TrendRequest request);
}
