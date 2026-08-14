package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.LoginRequest;
import com.apirest.backend.dtos.requests.users.RegisterRequest;
import com.apirest.backend.dtos.responses.users.LoginResponse;

public interface IAuthService {
    void register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}
