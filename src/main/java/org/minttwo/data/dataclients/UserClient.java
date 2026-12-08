package org.minttwo.data.dataclients;

import lombok.NonNull;
import org.minttwo.data.DataClient;
import org.minttwo.data.Db;
import org.minttwo.data.exception.AccessDeniedException;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.UserModel;
import org.minttwo.data.validators.UserValidator;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserClient extends DataClient<UserModel> {
    private final UserValidator validator;
    private final PasswordEncoder passwordEncoder;

    public UserClient(Db db, PasswordEncoder passwordEncoder) {
        super(db, UserModel.class);
        this.validator = new UserValidator();
        this.passwordEncoder = passwordEncoder;
    }

    public void createUser(@NonNull UserModel userModel) {
        validator.validate(userModel);

        userModel.setId(UUID.randomUUID().toString());
        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));
        userModel.setCreatedAt(LocalDateTime.now());
        userModel.setUpdatedAt(LocalDateTime.now());

        this.insert(userModel);
    }

    public UserModel loadById(@NonNull String id) {
        UserModel userModel = this.getById(id);

        if (userModel == null) {
            throw new NotFoundException(String.format("User with id %s not found", id), null);
        }

        return userModel;
    }

    public UserModel loginUser(@NonNull UserModel requestUser) {
        UserModel userModel = this.getByUniqueField("username", requestUser.getUsername());

        if (userModel == null) {
            throw new NotFoundException(
                    String.format("User with username %s not found", requestUser.getUsername()), null);
        }

        if (!passwordEncoder.matches(requestUser.getPassword(), userModel.getPassword())) {
            throw new AccessDeniedException(
                    String.format("Password for user with username %s is incorrect", requestUser.getUsername()), null);
        }

        return userModel;
    }
}