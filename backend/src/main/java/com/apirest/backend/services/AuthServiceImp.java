package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.users.LoginRequest;
import com.apirest.backend.dtos.requests.users.RegisterRequest;
import com.apirest.backend.dtos.responses.users.LoginResponse;
import com.apirest.backend.exceptions.InvalidCredentialsException;
import com.apirest.backend.exceptions.UserAlreadyExistsException;
import com.apirest.backend.exceptions.UserNotFoundException;
import com.apirest.backend.jwts.JwtService;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.repositories.IUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceImp implements IAuthService{

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImp(IUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public void register(RegisterRequest request) {
        Optional<UserModel> userByEmail = userRepository.findByEmail(request.getEmail());
        if(userByEmail.isPresent()) {
            throw new UserAlreadyExistsException("El usuario con email: " + request.getEmail() + " ya existe.");
        }
        UserModel userFinal = UserModel.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(userFinal);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Optional<UserModel> userByEmail = userRepository.findByEmail(request.getEmail());
        if(userByEmail.isEmpty()) {
            throw new UserNotFoundException(request.getEmail());
        }
        UserModel userExist = userByEmail.get();
        if(!passwordEncoder.matches(request.getPassword(), userExist.getPassword())) {
            throw new InvalidCredentialsException("Contraseña incorrecta. ");
        }
        String token = jwtService.getToken(userExist.getId(), userExist.getEmail());

        return new LoginResponse(token);
    }
}
