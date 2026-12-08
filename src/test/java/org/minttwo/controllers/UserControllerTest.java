package org.minttwo.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.data.exception.AccessDeniedException;
import org.minttwo.data.exception.InvalidInputException;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.CreateUserDto;
import org.minttwo.generated.api.GetUserResponseDto;
import org.minttwo.generated.api.LoginUserDto;
import org.minttwo.generated.api.LoginUserResponseDto;
import org.minttwo.generated.api.UserDto;
import org.minttwo.services.UserService;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {
    @Mock
    private UserService userService;

    @InjectMocks
    private UserController subject;

    @Captor
    private ArgumentCaptor<UserModel> userModelCaptor;

    @Test
    void testCreateUser_200() {
        CreateUserDto createUserDto = new CreateUserDto("test-email", "test-username", "test-password");

        subject.createUser(createUserDto);
        verify(userService, times(1)).createUser(userModelCaptor.capture());

        UserModel userModel = userModelCaptor.getValue();
        assertThat(userModel.getEmail()).isEqualTo("test-email");
        assertThat(userModel.getUsername()).isEqualTo("test-username");
    }

    @Test
    void testCreateUser_400() {
        CreateUserDto createUserDto = new CreateUserDto("test-email", "test-username", "test-password");

        doThrow(new InvalidInputException("Username is required and cannot be blank", null))
                .when(userService).createUser(any());

        assertThatThrownBy(() -> subject.createUser(createUserDto))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Username is required and cannot be blank");
    }

    @Test
    void testGetUser_200() {
        when(userService.getUser(anyString())).thenReturn(UserModel.builder()
                .id("id-456")
                .username("username-233")
                .email("email-123")
                .build());

        ResponseEntity<GetUserResponseDto> response = subject.getUser("id-456");
        UserDto userDto = Optional.ofNullable(response.getBody())
                .map(GetUserResponseDto::getUser)
                .orElse(null);

        assertNotNull(userDto);
        assertThat(userDto.getId()).isEqualTo("id-456");
        assertThat(userDto.getUsername()).isEqualTo("username-233");
        assertThat(userDto.getEmail()).isEqualTo("email-123");
    }

    @Test
    void testGetUser_404() {
        when(userService.getUser(anyString()))
                .thenThrow(new NotFoundException("User with id id-456 not found", null));

        assertThatThrownBy(() -> subject.getUser("id-456"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with id id-456 not found");
    }

    @Test
    void testLoginUser_200() {
        LoginUserDto loginUserDto = new LoginUserDto("my-username", "my-password");

        when(userService.loginUser(any())).thenReturn("mock-jwt-token");
        ResponseEntity<LoginUserResponseDto> response = subject.loginUser(loginUserDto);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getToken()).isEqualTo("mock-jwt-token");
    }

    @Test
    void testLoginUser_404() {
        LoginUserDto loginUserDto = new LoginUserDto("my-username", "my-password");

        doThrow(new NotFoundException("User with username my-username not found", null))
                .when(userService).loginUser(any(UserModel.class));

        assertThatThrownBy(() -> subject.loginUser(loginUserDto))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with username my-username not found");
    }

    @Test
    void testLoginUser_403() {
        LoginUserDto loginUserDto = new LoginUserDto("my-username", "my-password");

        doThrow(new AccessDeniedException("Password for user with username my-username is incorrect", null))
                .when(userService).loginUser(any(UserModel.class));

        assertThatThrownBy(() -> subject.loginUser(loginUserDto))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Password for user with username my-username is incorrect");
    }
}