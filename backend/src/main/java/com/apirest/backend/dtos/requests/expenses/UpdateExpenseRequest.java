package com.apirest.backend.dtos.requests.expenses;

import jakarta.validation.constraints.*;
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
public class UpdateExpenseRequest {
    @Size(max = 100, message = "El título debe ser de máximo 100 caracteres.")
    private String title;

    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0.")
    private BigDecimal amount;

    @Size(max = 20, message = "Categoría inválida.")
    @Pattern(regexp = "^(GROCERIES|LEISURE|ELECTRONICS|UTILITIES|CLOTHING|HEALTH|TRANSPORT|EDUCATION|OTHERS)$",
            message = "Categoría no válida. Opciones: GROCERIES, LEISURE, ELECTRONICS, UTILITIES, CLOTHING, HEALTH, TRANSPORT, EDUCATION, OTHERS")
    private String category;

    @PastOrPresent(message = "La fecha del gasto no puede ser futura.")
    private LocalDate expenseDate;

    @Size(max = 255, message = "La descripción debe ser de máximo 255 caracteres.")
    private String description;
}
