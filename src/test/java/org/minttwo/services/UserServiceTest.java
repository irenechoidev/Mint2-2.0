package org.minttwo.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.data.dataclients.UserClient;
import org.minttwo.data.exception.AccessDeniedException;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.UserModel;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserClient userClient;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService subject;

    @Captor
    private ArgumentCaptor<UserModel> userModelCaptor;

    @Test
    void testRegisterUser() {
        UserModel userModel = UserModel.builder()
                .id("new-user-id")
                .email("test@email.com")
                .username("testuser")
                .password("password123")
                .build();

        when(jwtService.generateToken(anyString(), anyString())).thenReturn("mock-token");

        String token = subject.registerUser(userModel);
        verify(userClient, times(1)).createUser(userModelCaptor.capture());

        assertThat(userModelCaptor.getValue().getEmail()).isEqualTo("test@email.com");
        assertThat(userModelCaptor.getValue().getUsername()).isEqualTo("testuser");
        assertThat(token).isEqualTo("mock-token");
    }

    @Test
    void testGetUser() {
        when(userClient.loadById("user-id-456")).thenReturn(UserModel.builder()
                .id("user-id-456")
                .username("irene")
                .email("irene@email.com")
                .build());

        UserModel result = subject.getUser("user-id-456");
        assertThat(result.getId()).isEqualTo("user-id-456");
        assertThat(result.getUsername()).isEqualTo("irene");
    }

    @Test
    void testGetUser_404() {
        when(userClient.loadById(anyString()))
                .thenThrow(new NotFoundException("User with id user-id-456 not found", null));

        assertThatThrownBy(() -> subject.getUser("user-id-456"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with id user-id-456 not found");
    }

    @Test
    void testLoginUser() {
        UserModel userModel = UserModel.builder()
                .username("irene")
                .password("password123")
                .build();

        when(userClient.loginUser(any())).thenReturn(UserModel.builder().id("user-id-1").username("irene").build());
        when(jwtService.generateToken(anyString(), anyString())).thenReturn("mock-token");

        String token = subject.loginUser(userModel);
        verify(userClient, times(1)).loginUser(userModelCaptor.capture());

        assertThat(userModelCaptor.getValue().getUsername()).isEqualTo("irene");
        assertThat(token).isEqualTo("mock-token");
    }

    @Test
    void testLoginUser_404() {
        doThrow(new NotFoundException("User with username irene not found", null))
                .when(userClient).loginUser(any());

        assertThatThrownBy(() -> subject.loginUser(UserModel.builder()
                .username("irene").password("password123").build()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with username irene not found");
    }

    @Test
    void testLoginUser_403() {
        doThrow(new AccessDeniedException("Password for user with username irene is incorrect", null))
                .when(userClient).loginUser(any());

        assertThatThrownBy(() -> subject.loginUser(UserModel.builder()
                .username("irene").password("wrong-password").build()))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Password for user with username irene is incorrect");
    }
}