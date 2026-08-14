package com.apirest.backend.controllers;

import com.apirest.backend.dtos.requests.users.UpdateProfileRequest;
import com.apirest.backend.dtos.responses.users.ProfileResponse;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.services.IUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/users")
public class UserController {

    private final IUserService userService;

    public UserController(IUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getProfile(@AuthenticationPrincipal UserModel user) {
        ProfileResponse response = userService.getProfile(user.getId().toString());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            @AuthenticationPrincipal UserModel user,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        ProfileResponse response = userService.updateProfile(user.getId().toString(), request);
        return ResponseEntity.ok(response);
    }
}
