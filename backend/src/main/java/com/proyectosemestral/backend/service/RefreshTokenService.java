package com.proyectosemestral.backend.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyectosemestral.backend.model.RefreshToken;
import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String createRefreshTokenForUser(Usuarios user, int daysValid) {
        String token = UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString();
        String tokenHash = hashToken(token);

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(tokenHash);
        rt.setExpiresAt(LocalDateTime.now().plusDays(daysValid));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);
        return token;
    }

    public Optional<RefreshToken> findValidByToken(String token) {
        String hash = hashToken(token);
        Optional<RefreshToken> maybe = refreshTokenRepository.findByTokenHash(hash);
        if (maybe.isPresent()) {
            RefreshToken rt = maybe.get();
            if (!rt.isRevoked() && rt.getExpiresAt().isAfter(LocalDateTime.now())) {
                return Optional.of(rt);
            }
        }
        return Optional.empty();
    }

    @Transactional
    public void revoke(RefreshToken rt) {
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        refreshTokenRepository.deleteByUsuarios_Id(userId);
    }

    private String hashToken(String token) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}