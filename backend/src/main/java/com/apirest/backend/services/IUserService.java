package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.UpdateProfileRequest;
import com.apirest.backend.dtos.responses.users.ProfileResponse;

public interface IUserService {
    ProfileResponse getProfile(Long userId);
    ProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
}
