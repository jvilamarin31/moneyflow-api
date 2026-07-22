package com.apirest.backend.dtos.responses.users;

import com.apirest.backend.models.enums.CurrencyUser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileResponse {
    private String name;
    private String email;
    private CurrencyUser defaultCurrency;
}
