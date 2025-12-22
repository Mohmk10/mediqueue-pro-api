package com.mediqueue.security.service;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.common.exception.AuthenticationException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.security.entity.RefreshToken;
import com.mediqueue.security.entity.User;
import com.mediqueue.security.jwt.JwtTokenProvider;
import com.mediqueue.security.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        String token = jwtTokenProvider.generateRefreshToken();
        String tokenHash = passwordEncoder.encode(token);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpirationMs() / 1000))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        refreshToken.setTokenHash(token);
        return refreshToken;
    }

    @Transactional(readOnly = true)
    public RefreshToken verifyRefreshToken(String token) {
        return refreshTokenRepository.findAll().stream()
                .filter(rt -> passwordEncoder.matches(token, rt.getTokenHash()))
                .findFirst()
                .map(rt -> {
                    if (!rt.isValid()) {
                        throw new AuthenticationException(ErrorCode.REFRESH_TOKEN_EXPIRED);
                    }
                    return rt;
                })
                .orElseThrow(() -> new AuthenticationException(ErrorCode.REFRESH_TOKEN_INVALID));
    }

    @Transactional
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.revokeAllByUser(user);
    }

    @Transactional
    public void revokeToken(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Cleaning up expired refresh tokens");
        refreshTokenRepository.deleteAllExpiredTokens();
    }

}
