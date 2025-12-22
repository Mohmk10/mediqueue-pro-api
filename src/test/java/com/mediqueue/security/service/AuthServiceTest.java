package com.mediqueue.security.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ValidationException;
import com.mediqueue.security.dto.AuthResponse;
import com.mediqueue.security.dto.LoginRequest;
import com.mediqueue.security.dto.RegisterRequest;
import com.mediqueue.security.entity.RefreshToken;
import com.mediqueue.security.entity.User;
import com.mediqueue.security.jwt.JwtTokenProvider;
import com.mediqueue.security.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .phone("+221771234567")
                .passwordHash("encodedPassword")
                .role(UserRole.PATIENT)
                .emailVerified(false)
                .phoneVerified(false)
                .isActive(true)
                .build();

        registerRequest = RegisterRequest.builder()
                .email("test@example.com")
                .phone("+221771234567")
                .password("Password123")
                .confirmPassword("Password123")
                .role(UserRole.PATIENT)
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("Password123")
                .build();
    }

    @Nested
    @DisplayName("register")
    class RegisterTests {

        @Test
        @DisplayName("should register user successfully")
        void shouldRegisterUserSuccessfully() {
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(userRepository.existsByPhone(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(jwtTokenProvider.generateAccessToken(anyString())).thenReturn("accessToken");
            when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(900000L);
            
            RefreshToken refreshToken = RefreshToken.builder()
                    .tokenHash("refreshToken")
                    .user(testUser)
                    .build();
            when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);

            AuthResponse response = authService.register(registerRequest);

            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("accessToken");
            assertThat(response.getRefreshToken()).isEqualTo("refreshToken");
            assertThat(response.getUser().getEmail()).isEqualTo("test@example.com");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("should throw exception when passwords do not match")
        void shouldThrowExceptionWhenPasswordsDoNotMatch() {
            registerRequest.setConfirmPassword("DifferentPassword123");

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("should throw exception when email already exists")
        void shouldThrowExceptionWhenEmailAlreadyExists() {
            when(userRepository.existsByEmail(anyString())).thenReturn(true);

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class);
        }

        @Test
        @DisplayName("should throw exception when phone already exists")
        void shouldThrowExceptionWhenPhoneAlreadyExists() {
            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(userRepository.existsByPhone(anyString())).thenReturn(true);

            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class);
        }
    }

    @Nested
    @DisplayName("login")
    class LoginTests {

        @Test
        @DisplayName("should login user successfully")
        void shouldLoginUserSuccessfully() {
            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn(testUser);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(jwtTokenProvider.generateAccessToken(anyString())).thenReturn("accessToken");
            when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(900000L);
            
            RefreshToken refreshToken = RefreshToken.builder()
                    .tokenHash("refreshToken")
                    .user(testUser)
                    .build();
            when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);

            AuthResponse response = authService.login(loginRequest);

            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("accessToken");
            assertThat(response.getUser().getEmail()).isEqualTo("test@example.com");
        }
    }

}
