package com.proyectosemestral.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Usuarios usuarios;

    @Column(name = "token_hash", length = 512)
    private String tokenHash;

    private LocalDateTime issuedAt = LocalDateTime.now();
    private LocalDateTime expiresAt;
    private boolean revoked = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuarios getUser() { return usuarios; }
    public void setUser(Usuarios usuarios) { this.usuarios = usuarios; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }
}

