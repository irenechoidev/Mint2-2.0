package org.minttwo.controllers.adapters;

import lombok.NonNull;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.LoginRequestDto;
import org.minttwo.generated.api.RegisterRequestDto;
import org.minttwo.generated.api.UserDto;

public class UserAdapter {
    @NonNull
    public UserDto toUserDto(@NonNull UserModel userModel) {
        return new UserDto(userModel.getId(), userModel.getEmail(), userModel.getUsername());
    }

    @NonNull
    public UserModel toLoginUserModel(@NonNull LoginRequestDto loginRequestDto) {
        return UserModel.builder()
                .username(loginRequestDto.getUsername())
                .password(loginRequestDto.getPassword())
                .build();
    }

    @NonNull
    public UserModel toRegisterUserModel(@NonNull RegisterRequestDto registerRequestDto) {
        return UserModel.builder()
                .email(registerRequestDto.getEmail())
                .username(registerRequestDto.getUsername())
                .password(registerRequestDto.getPassword())
                .build();
    }
}