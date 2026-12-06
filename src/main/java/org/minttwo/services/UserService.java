package org.minttwo.services;

import lombok.NonNull;
import org.minttwo.data.dataclients.UserClient;
import org.minttwo.data.models.UserModel;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserClient userClient;

    public UserService(UserClient userClient) {
        this.userClient = userClient;
    }

    public void createUser(@NonNull UserModel userModel) {
        userClient.createUser(userModel);
    }

    public UserModel getUser(@NonNull String id) {
        return userClient.loadById(id);
    }

    public void loginUser(@NonNull UserModel userModel) {
        userClient.loginUser(userModel);
    }
}