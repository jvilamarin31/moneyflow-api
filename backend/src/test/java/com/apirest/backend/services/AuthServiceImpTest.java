package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.LoginRequest;
import com.apirest.backend.dtos.requests.users.RegisterRequest;
import com.apirest.backend.dtos.responses.users.LoginResponse;
import com.apirest.backend.exceptions.InvalidCredentialsException;
import com.apirest.backend.exceptions.UserAlreadyExistsException;
import com.apirest.backend.exceptions.UserNotFoundException;
import com.apirest.backend.jwts.JwtService;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.models.enums.CurrencyUser;
import com.apirest.backend.repositories.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImpTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImp authService;

    private UserModel createUser() {
        return UserModel.builder()
                .id(123L)
                .email("test@gmail.com")
                .password("encodedPassword")
                .name("nameTest")
                .defaultCurrency(CurrencyUser.COP)
                .build();
    }

    @Test
    void registerUser_shouldSavedUser() {
        //Given
        RegisterRequest request = RegisterRequest.builder()
                .email("newUser@gmail.com")
                .name("new user")
                .password("NewUser123!")
                .build();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        //When
        authService.register(request);

        //Then
        verify(userRepository, times(1)).save(any(UserModel.class));
    }

    @Test
    void registerUser_whenEmailAlreadyExist_shouldThrowException() {
        //Given
        UserModel userSaved = createUser();
        RegisterRequest request = RegisterRequest.builder()
                .email(userSaved.getEmail())
                .name("new user")
                .password("NewUser123!")
                .build();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(userSaved));

        //When y Then
        assertThrows(UserAlreadyExistsException.class, ()-> authService.register(request));
        verify(userRepository,never()).save(any(UserModel.class));
    }

    @Test
    void loginUser_whenTheCredentialsAreValid_shouldReturnToken() {
        //Given
        UserModel userSaved = createUser();
        LoginRequest request = LoginRequest.builder()
                .email(userSaved.getEmail())
                .password("Test123!")
                .build();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(userSaved));
        when(passwordEncoder.matches(request.getPassword(),userSaved.getPassword())).thenReturn(true);
        when(jwtService.getToken(userSaved.getId() , userSaved.getEmail())).thenReturn("mocked-jwt-token");

        //When
        LoginResponse response = authService.login(request);

        //Then
        assertNotNull(response);
        assertEquals("mocked-jwt-token", response.getToken());
        verify(jwtService, times(1)).getToken(userSaved.getId(), userSaved.getEmail());
    }

    @Test
    void loginUser_whenUserIsNotFound_shouldThrowException() {
        //Given
        LoginRequest request = LoginRequest.builder()
                .email("try@gamil.com")
                .password("Test123!")
                .build();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        //When y Then
        assertThrows(UserNotFoundException.class, () -> authService.login(request));
    }

    @Test
    void loginUser_whenTheCredentialsAreNotValid_shouldThrowException() {
        //Given
        UserModel userSaved = createUser();
        LoginRequest request = LoginRequest.builder()
                .email(userSaved.getEmail())
                .password("Test123!")
                .build();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(userSaved));
        when(passwordEncoder.matches(request.getPassword(),userSaved.getPassword())).thenReturn(false);

        //When
        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }

}
