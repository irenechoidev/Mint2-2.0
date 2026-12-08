package org.minttwo.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.data.exception.AccessDeniedException;
import org.minttwo.data.exception.InvalidInputException;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.AuthResponseDto;
import org.minttwo.generated.api.LoginRequestDto;
import org.minttwo.generated.api.RegisterRequestDto;
import org.minttwo.services.UserService;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController subject;

    @Captor
    private ArgumentCaptor<UserModel> userModelCaptor;

    @Test
    void testLogin_200() {
        LoginRequestDto loginRequestDto = new LoginRequestDto("my-username", "my-password");

        when(userService.loginUser(any())).thenReturn("mock-jwt-token");
        ResponseEntity<AuthResponseDto> response = subject.login(loginRequestDto);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getToken()).isEqualTo("mock-jwt-token");
    }

    @Test
    void testLogin_404() {
        LoginRequestDto loginRequestDto = new LoginRequestDto("my-username", "my-password");

        doThrow(new NotFoundException("User with username my-username not found", null))
                .when(userService).loginUser(any(UserModel.class));

        assertThatThrownBy(() -> subject.login(loginRequestDto))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with username my-username not found");
    }

    @Test
    void testLogin_403() {
        LoginRequestDto loginRequestDto = new LoginRequestDto("my-username", "my-password");

        doThrow(new AccessDeniedException("Password for user with username my-username is incorrect", null))
                .when(userService).loginUser(any(UserModel.class));

        assertThatThrownBy(() -> subject.login(loginRequestDto))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Password for user with username my-username is incorrect");
    }

    @Test
    void testRegister_200() {
        RegisterRequestDto registerRequestDto = new RegisterRequestDto("test-email", "test-username", "test-password");

        when(userService.registerUser(any())).thenReturn("mock-jwt-token");
        ResponseEntity<AuthResponseDto> response = subject.register(registerRequestDto);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getToken()).isEqualTo("mock-jwt-token");
    }

    @Test
    void testRegister_400() {
        RegisterRequestDto registerRequestDto = new RegisterRequestDto("test-email", "test-username", "test-password");

        doThrow(new InvalidInputException("Username is required and cannot be blank", null))
                .when(userService).registerUser(any());

        assertThatThrownBy(() -> subject.register(registerRequestDto))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Username is required and cannot be blank");
    }
}