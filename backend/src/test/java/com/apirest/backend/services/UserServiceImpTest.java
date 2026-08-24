package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.UpdateProfileRequest;
import com.apirest.backend.dtos.responses.users.ProfileResponse;
import com.apirest.backend.exceptions.UserNotFoundException;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.models.enums.CurrencyUser;
import com.apirest.backend.repositories.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImpTest {

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private UserServiceImp userService;

    private UserModel createUser() {
        return UserModel.builder()
                .id(123L)
                .email("test@gmail.com")
                .name("nameTest")
                .defaultCurrency(CurrencyUser.COP)
                .build();
    }

    @Test
    void getProfile_whenUserIsFound_shouldReturnProfileResponse() {
        //Given
        UserModel userSaved = createUser();
        Long userId = userSaved.getId();
        when(userRepository.findById(userId)).thenReturn(Optional.of(userSaved));

        //When
        ProfileResponse response = userService.getProfile(userId);

        //Then
        assertNotNull(response);
        assertEquals(userSaved.getName(), response.getName());
        assertEquals(userSaved.getEmail(), response.getEmail());
        assertEquals(userSaved.getDefaultCurrency(), response.getDefaultCurrency());
    }

    @Test
    void getProfile_whenUserIsNotFound_shouldThrowException() {
        //Given
        Long userId = 147L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        //When y Then
        assertThrows(UserNotFoundException.class, () -> userService.getProfile(userId));
    }

    @Test
    void updateProfile_whenUserIsFound_shouldReturnProfileResponse() {
        //Given
        UserModel userSaved = createUser();
        Long userId = userSaved.getId();
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .name("new name")
                .defaultCurrency("EUR")
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(userSaved));

        //When
        ProfileResponse response= userService.updateProfile(userId, request);

        //Then
        assertNotNull(response);
        assertEquals(request.getName(), response.getName());
        assertEquals(request.getDefaultCurrency(), response.getDefaultCurrency().toString());
    }

    @Test
    void updateProfile_whenUserIsNotFound_shouldThrowException() {
        //Given
        Long userId = 147L;
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .name("new name")
                .defaultCurrency("EUR")
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        //When y Then
        assertThrows(UserNotFoundException.class, () -> userService.updateProfile(userId, request));
    }

    @Test
    void updateProfile_whenOnlyNameProvided_shouldKeepOtherFields() {
        //Given
        UserModel userSaved = createUser();
        Long userId = userSaved.getId();
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .name("new name")
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(userSaved));

        //When
        ProfileResponse response= userService.updateProfile(userId, request);

        //Then
        assertNotNull(response);
        assertEquals(request.getName(), response.getName());
        assertEquals(userSaved.getDefaultCurrency(), response.getDefaultCurrency());
    }
}
