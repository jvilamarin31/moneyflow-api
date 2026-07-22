package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.LoginRequest;
import com.apirest.backend.dtos.requests.users.RegisterRequest;
import com.apirest.backend.dtos.responses.users.LoginResponse;

public interface IAuthService {
    public void register(RegisterRequest request);
    public LoginResponse login(LoginRequest request);
}
