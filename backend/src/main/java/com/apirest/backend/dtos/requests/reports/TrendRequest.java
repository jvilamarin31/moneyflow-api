package com.apirest.backend.dtos.requests.reports;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrendRequest {
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "El mes de inicio debe tener el formato YYYY-MM (ej. 2026-01).")
    private String startMonth;
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "El mes final debe tener el formato YYYY-MM (ej. 2026-07).")
    private String endMonth;
}
