package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.UpdateProfileRequest;
import com.apirest.backend.dtos.responses.users.ProfileResponse;
import com.apirest.backend.exceptions.UserNotFoundException;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.models.enums.CurrencyUser;
import com.apirest.backend.repositories.IUserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImp implements IUserService{

    private final IUserRepository userRepository;

    public UserServiceImp(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ProfileResponse getProfile(String userId) {
        Long userIdLong = Long.parseLong(userId);
        Optional<UserModel> userById = userRepository.findById(userIdLong);
        if (userById.isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        UserModel userExist = userById.get();

        return ProfileResponse.builder()
                .name(userExist.getName())
                .email(userExist.getEmail())
                .defaultCurrency(userExist.getDefaultCurrency())
                .build();
    }

    @Override
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        Long userIdLong = Long.parseLong(userId);
        Optional<UserModel> userById = userRepository.findById(userIdLong);
        if (userById.isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        UserModel userExist = userById.get();

        if (request.getName() != null && !request.getName().isBlank()) {
            userExist.setName(request.getName());
        }
        if (request.getDefaultCurrency() != null && !request.getDefaultCurrency().isBlank()) {
            CurrencyUser DefaultCurrencyEnum = CurrencyUser.valueOf(request.getDefaultCurrency());
        }

        userRepository.save(userExist);
        return ProfileResponse.builder()
                .name(userExist.getName())
                .email(userExist.getEmail())
                .defaultCurrency(userExist.getDefaultCurrency())
                .build();
    }
}
