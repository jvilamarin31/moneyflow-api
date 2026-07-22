package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.UpdateProfileRequest;
import com.apirest.backend.dtos.responses.users.ProfileResponse;

public interface IUserService {
    public ProfileResponse getProfile(String userId);
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest request);
}
