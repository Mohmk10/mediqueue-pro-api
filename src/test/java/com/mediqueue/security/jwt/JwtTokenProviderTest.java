package com.mediqueue.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @Mock
    private JwtProperties jwtProperties;

    private JwtTokenProvider jwtTokenProvider;

    private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
            "this-is-a-test-secret-key-that-is-at-least-256-bits-long-for-testing".getBytes()
    );
    private static final long ACCESS_TOKEN_EXPIRATION = 900000L;
    private static final long REFRESH_TOKEN_EXPIRATION = 604800000L;

    @BeforeEach
    void setUp() {
        lenient().when(jwtProperties.getSecret()).thenReturn(TEST_SECRET);
        lenient().when(jwtProperties.getAccessTokenExpiration()).thenReturn(ACCESS_TOKEN_EXPIRATION);
        lenient().when(jwtProperties.getRefreshTokenExpiration()).thenReturn(REFRESH_TOKEN_EXPIRATION);
        jwtTokenProvider = new JwtTokenProvider(jwtProperties);
    }

    @Nested
    @DisplayName("generateAccessToken")
    class GenerateAccessTokenTests {

        @Test
        @DisplayName("should generate valid access token")
        void shouldGenerateValidAccessToken() {
            String email = "test@example.com";

            String token = jwtTokenProvider.generateAccessToken(email);

            assertThat(token).isNotNull();
            assertThat(token).isNotEmpty();
            assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        }

        @Test
        @DisplayName("should extract email from token")
        void shouldExtractEmailFromToken() {
            String email = "test@example.com";
            String token = jwtTokenProvider.generateAccessToken(email);

            String extractedEmail = jwtTokenProvider.getEmailFromToken(token);

            assertThat(extractedEmail).isEqualTo(email);
        }
    }

    @Nested
    @DisplayName("generateRefreshToken")
    class GenerateRefreshTokenTests {

        @Test
        @DisplayName("should generate unique refresh token")
        void shouldGenerateUniqueRefreshToken() {
            String token1 = jwtTokenProvider.generateRefreshToken();
            String token2 = jwtTokenProvider.generateRefreshToken();

            assertThat(token1).isNotNull();
            assertThat(token2).isNotNull();
            assertThat(token1).isNotEqualTo(token2);
        }
    }

    @Nested
    @DisplayName("validateToken")
    class ValidateTokenTests {

        @Test
        @DisplayName("should return true for valid token")
        void shouldReturnTrueForValidToken() {
            String token = jwtTokenProvider.generateAccessToken("test@example.com");

            boolean isValid = jwtTokenProvider.validateToken(token);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("should return false for invalid token")
        void shouldReturnFalseForInvalidToken() {
            boolean isValid = jwtTokenProvider.validateToken("invalid.token.here");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("should return false for empty token")
        void shouldReturnFalseForEmptyToken() {
            boolean isValid = jwtTokenProvider.validateToken("");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("should return false for null token")
        void shouldReturnFalseForNullToken() {
            boolean isValid = jwtTokenProvider.validateToken(null);

            assertThat(isValid).isFalse();
        }
    }

    @Nested
    @DisplayName("getExpirationMs")
    class GetExpirationMsTests {

        @Test
        @DisplayName("should return correct access token expiration")
        void shouldReturnCorrectAccessTokenExpiration() {
            assertThat(jwtTokenProvider.getAccessTokenExpirationMs()).isEqualTo(ACCESS_TOKEN_EXPIRATION);
        }

        @Test
        @DisplayName("should return correct refresh token expiration")
        void shouldReturnCorrectRefreshTokenExpiration() {
            assertThat(jwtTokenProvider.getRefreshTokenExpirationMs()).isEqualTo(REFRESH_TOKEN_EXPIRATION);
        }
    }

}
