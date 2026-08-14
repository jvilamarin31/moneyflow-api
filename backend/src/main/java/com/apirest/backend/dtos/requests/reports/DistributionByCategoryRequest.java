package com.apirest.backend.dtos.requests.reports;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DistributionByCategoryRequest {
    @Min(value = 2000, message = "El año debe ser mayor o igual a 2000.")
    private Integer year;
    @Min(value = 1, message = "El mes debe estar entre 1 y 12.")
    @Max(value = 12, message = "El mes debe estar entre 1 y 12.")
    private Integer month;
}
