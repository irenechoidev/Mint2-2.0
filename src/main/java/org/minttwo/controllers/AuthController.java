package org.minttwo.controllers;

import org.minttwo.controllers.adapters.UserAdapter;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.AuthApi;
import org.minttwo.generated.api.AuthResponseDto;
import org.minttwo.generated.api.LoginRequestDto;
import org.minttwo.generated.api.RegisterRequestDto;
import org.minttwo.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController implements AuthApi {

    private final UserService userService;
    private final UserAdapter userAdapter;

    public AuthController(UserService userService) {
        this.userService = userService;
        this.userAdapter = new UserAdapter();
    }

    @Override
    public ResponseEntity<AuthResponseDto> login(LoginRequestDto loginRequestDto) {
        UserModel userModel = userAdapter.toLoginUserModel(loginRequestDto);
        String token = userService.loginUser(userModel);
        return ResponseEntity.ok(new AuthResponseDto(token));
    }

    @Override
    public ResponseEntity<AuthResponseDto> register(RegisterRequestDto registerRequestDto) {
        UserModel userModel = userAdapter.toRegisterUserModel(registerRequestDto);
        String token = userService.registerUser(userModel);
        return ResponseEntity.ok(new AuthResponseDto(token));
    }
}