package org.minttwo.services;

import lombok.NonNull;
import org.minttwo.data.dataclients.UserClient;
import org.minttwo.data.models.UserModel;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserClient userClient;
    private final JwtService jwtService;

    public UserService(UserClient userClient, JwtService jwtService) {
        this.userClient = userClient;
        this.jwtService = jwtService;
    }

    public String registerUser(@NonNull UserModel userModel) {
        userClient.createUser(userModel);
        return jwtService.generateToken(userModel.getId(), userModel.getUsername());
    }

    public UserModel getUser(@NonNull String id) {
        return userClient.loadById(id);
    }

    public String loginUser(@NonNull UserModel userModel) {
        UserModel loggedInUser = userClient.loginUser(userModel);
        return jwtService.generateToken(loggedInUser.getId(), loggedInUser.getUsername());
    }
}