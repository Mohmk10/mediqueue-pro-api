package com.mediqueue.security.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.AuthenticationException;
import com.mediqueue.security.entity.RefreshToken;
import com.mediqueue.security.entity.User;
import com.mediqueue.security.jwt.JwtTokenProvider;
import com.mediqueue.security.repository.RefreshTokenRepository;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private User testUser;
    private RefreshToken testRefreshToken;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("user@test.com")
                .role(UserRole.PATIENT)
                .build();

        testRefreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .tokenHash("hashedToken123")
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
    }

    @Nested
    @DisplayName("createRefreshToken")
    class CreateRefreshTokenTests {

        @Test
        @DisplayName("should create refresh token successfully")
        void shouldCreateRefreshTokenSuccessfully() {
            String rawToken = "rawToken123";
            String hashedToken = "hashedToken123";

            when(jwtTokenProvider.generateRefreshToken()).thenReturn(rawToken);
            when(jwtTokenProvider.getRefreshTokenExpirationMs()).thenReturn(604800000L);
            when(passwordEncoder.encode(rawToken)).thenReturn(hashedToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            RefreshToken result = refreshTokenService.createRefreshToken(testUser);

            assertThat(result).isNotNull();
            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }

        @Test
        @DisplayName("should set correct expiration time")
        void shouldSetCorrectExpirationTime() {
            String rawToken = "rawToken123";
            long expirationMs = 604800000L;

            when(jwtTokenProvider.generateRefreshToken()).thenReturn(rawToken);
            when(jwtTokenProvider.getRefreshTokenExpirationMs()).thenReturn(expirationMs);
            when(passwordEncoder.encode(rawToken)).thenReturn("hashedToken");
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            RefreshToken result = refreshTokenService.createRefreshToken(testUser);

            assertThat(result.getExpiresAt()).isAfter(LocalDateTime.now());
        }
    }

    @Nested
    @DisplayName("verifyRefreshToken")
    class VerifyRefreshTokenTests {

        @Test
        @DisplayName("should verify valid refresh token")
        void shouldVerifyValidRefreshToken() {
            String rawToken = "rawToken123";

            when(refreshTokenRepository.findAll()).thenReturn(List.of(testRefreshToken));
            when(passwordEncoder.matches(rawToken, testRefreshToken.getTokenHash())).thenReturn(true);

            RefreshToken result = refreshTokenService.verifyRefreshToken(rawToken);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testRefreshToken.getId());
        }

        @Test
        @DisplayName("should throw exception when token not found")
        void shouldThrowExceptionWhenTokenNotFound() {
            String rawToken = "unknownToken";

            when(refreshTokenRepository.findAll()).thenReturn(List.of(testRefreshToken));
            when(passwordEncoder.matches(rawToken, testRefreshToken.getTokenHash())).thenReturn(false);

            assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken(rawToken))
                    .isInstanceOf(AuthenticationException.class);
        }

        @Test
        @DisplayName("should throw exception when token expired")
        void shouldThrowExceptionWhenTokenExpired() {
            String rawToken = "rawToken123";
            testRefreshToken.setExpiresAt(LocalDateTime.now().minusDays(1));

            when(refreshTokenRepository.findAll()).thenReturn(List.of(testRefreshToken));
            when(passwordEncoder.matches(rawToken, testRefreshToken.getTokenHash())).thenReturn(true);

            assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken(rawToken))
                    .isInstanceOf(AuthenticationException.class);
        }

        @Test
        @DisplayName("should throw exception when token revoked")
        void shouldThrowExceptionWhenTokenRevoked() {
            String rawToken = "rawToken123";
            testRefreshToken.setRevoked(true);

            when(refreshTokenRepository.findAll()).thenReturn(List.of(testRefreshToken));
            when(passwordEncoder.matches(rawToken, testRefreshToken.getTokenHash())).thenReturn(true);

            assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken(rawToken))
                    .isInstanceOf(AuthenticationException.class);
        }
    }

    @Nested
    @DisplayName("revokeAllUserTokens")
    class RevokeAllUserTokensTests {

        @Test
        @DisplayName("should revoke all user tokens")
        void shouldRevokeAllUserTokens() {
            refreshTokenService.revokeAllUserTokens(testUser);

            verify(refreshTokenRepository).revokeAllByUser(testUser);
        }
    }

    @Nested
    @DisplayName("revokeToken")
    class RevokeTokenTests {

        @Test
        @DisplayName("should revoke token successfully")
        void shouldRevokeTokenSuccessfully() {
            refreshTokenService.revokeToken(testRefreshToken);

            assertThat(testRefreshToken.getRevoked()).isTrue();
            verify(refreshTokenRepository).save(testRefreshToken);
        }
    }

    @Nested
    @DisplayName("cleanupExpiredTokens")
    class CleanupExpiredTokensTests {

        @Test
        @DisplayName("should cleanup expired tokens")
        void shouldCleanupExpiredTokens() {
            refreshTokenService.cleanupExpiredTokens();

            verify(refreshTokenRepository).deleteAllExpiredTokens();
        }
    }

}
