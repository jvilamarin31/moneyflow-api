package com.apirest.backend.dtos.responses.reports;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MonthlySummaryResponse {
    private BigDecimal total;
    private BigDecimal averagePerDay;
    private Long totalTransactions;
    private String topCategory;
    private BigDecimal topCategoryAmount;
    private String currency;
}
