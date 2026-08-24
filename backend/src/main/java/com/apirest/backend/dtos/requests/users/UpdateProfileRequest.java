package com.apirest.backend.dtos.requests.users;

import com.apirest.backend.models.enums.CategoryExpense;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateProfileRequest {
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String name;
    @Pattern(regexp = "USD|COP|EUR", message = "Modena no valida. Los valores permitidos son: USD, COP Y EUR")
    private String defaultCurrency;
}
