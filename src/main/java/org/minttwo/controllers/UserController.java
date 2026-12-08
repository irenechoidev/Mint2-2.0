package org.minttwo.controllers;

import org.minttwo.controllers.adapters.UserAdapter;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.CreateUserDto;
import org.minttwo.generated.api.GetUserResponseDto;
import org.minttwo.generated.api.LoginUserDto;
import org.minttwo.generated.api.LoginUserResponseDto;
import org.minttwo.generated.api.UserDto;
import org.minttwo.generated.api.UsersApi;
import org.minttwo.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements UsersApi {
    private final UserService userService;
    private final UserAdapter userAdapter;

    public UserController(UserService userService) {
        this.userService = userService;
        this.userAdapter = new UserAdapter();
    }

    @Override
    public ResponseEntity<GetUserResponseDto> getUser(String id) {
        UserModel userModel = userService.getUser(id);
        UserDto userDto = userAdapter.toUserDto(userModel);
        return ResponseEntity.ok(new GetUserResponseDto(userDto));
    }

    @Override
    public ResponseEntity<LoginUserResponseDto> loginUser(LoginUserDto loginUserDto) {
        UserModel userModel = userAdapter.toLoginUserModel(loginUserDto);
        String token = userService.loginUser(userModel);
        return ResponseEntity.ok(new LoginUserResponseDto(token));
    }

    @Override
    public ResponseEntity<Void> createUser(CreateUserDto createUserDto) {
        UserModel userModel = userAdapter.toCreateUserModel(createUserDto);
        userService.createUser(userModel);
        return ResponseEntity.ok().build();
    }
}