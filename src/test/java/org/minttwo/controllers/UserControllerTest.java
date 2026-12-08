package org.minttwo.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.UserModel;
import org.minttwo.generated.api.GetUserResponseDto;
import org.minttwo.generated.api.UserDto;
import org.minttwo.services.UserService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {
    @Mock
    private UserService userService;

    @InjectMocks
    private UserController subject;

    @Test
    void testGetMe_200() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("id-456", null, List.of()));

        when(userService.getUser("id-456")).thenReturn(UserModel.builder()
                .id("id-456")
                .username("username-233")
                .email("email-123")
                .build());

        ResponseEntity<GetUserResponseDto> response = subject.getMe();
        UserDto userDto = Optional.ofNullable(response.getBody())
                .map(GetUserResponseDto::getUser)
                .orElse(null);

        assertNotNull(userDto);
        assertThat(userDto.getId()).isEqualTo("id-456");
        assertThat(userDto.getUsername()).isEqualTo("username-233");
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
}