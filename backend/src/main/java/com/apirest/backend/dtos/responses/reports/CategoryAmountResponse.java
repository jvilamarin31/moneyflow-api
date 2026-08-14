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
public class CategoryAmountResponse {
    private String category;
    private BigDecimal amount;
    private BigDecimal percentage;
}
