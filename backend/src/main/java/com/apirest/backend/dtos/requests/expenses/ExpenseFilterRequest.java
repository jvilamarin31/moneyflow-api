package com.apirest.backend.dtos.requests.expenses;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseFilterRequest {
    @Size(max = 255, message = "La categoría no puede tener más de 255 caracteres.")
    @Pattern(regexp = "^(GROCERIES|LEISURE|ELECTRONICS|UTILITIES|CLOTHING|HEALTH|TRANSPORT|EDUCATION|OTHERS)$",
            message = "Categoria no válida. Opciones: GROCERIES, LEISURE, ELECTRONICS, UTILITIES, CLOTHING, HEALTH, TRANSPORT, EDUCATION, OTHERS;")
    private String category;
    @Pattern(regexp = "^(LAST_WEEK|LAST_MONTH|LAST_3_MONTHS)$",
            message = "Período no válido. Opciones: LAST_WEEK, LAST_MONTH, LAST_3_MONTHS")
    private String expensePeriod;
    @PastOrPresent(message = "La fecha de inicio no puede ser futura.")
    private LocalDate expenseStartDate;
    @PastOrPresent(message = "La fecha fin no puede ser futura.")
    private LocalDate expenseEndDate;
    @DecimalMin(value = "0.01", message = "El monto mínimo debe ser mayor a 0.")
    private BigDecimal minAmount;
    @DecimalMin(value = "0.01", message = "El monto máximo debe ser mayor a 0.")
    private BigDecimal maxAmount;

}
