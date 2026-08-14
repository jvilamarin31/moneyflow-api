package com.apirest.backend.dtos.responses.expenses;

import com.apirest.backend.models.enums.CategoryExpense;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DetailExpenseResponse {
    private Long id;
    private String title;
    private BigDecimal amount;
    private CategoryExpense category;
    private String description;
    private LocalDate expenseDate;
}
