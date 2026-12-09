package com.agentgate.admin.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "admin_invitations")
public class AdminInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "invited_by", nullable = false, length = 100)
    private String invitedBy;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected AdminInvitation() {
    }

    public AdminInvitation(
            String email,
            String tokenHash,
            String invitedBy,
            Instant expiresAt) {

        this.email = AdminAccount.normalizeEmail(email);
        this.tokenHash = requireText(tokenHash, "Token hash");
        this.invitedBy = AdminAccount.normalizeUsername(invitedBy);

        if (!this.tokenHash.matches("[a-f0-9]{64}")) {
            throw new IllegalArgumentException("Token hash must be a SHA-256 hex digest.");
        }

        if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Invitation expiry must be in the future.");
        }

        this.expiresAt = expiresAt;
    }

    @PrePersist
    void beforeInsert() {
        createdAt = Instant.now();
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public boolean isUsable(Instant now) {
        return consumedAt == null
            && revokedAt == null
            && !isExpired(now);
    }

    public void consume(Instant now) {
        if (!isUsable(now)) {
            throw new IllegalStateException("Invitation is no longer usable.");
        }
        consumedAt = now;
    }

    public void revoke(Instant now) {
        if (consumedAt != null || revokedAt != null) {
            throw new IllegalStateException("Invitation has already been used or revoked.");
        }
        revokedAt = now;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getTokenHash() { return tokenHash; }
    public String getInvitedBy() { return invitedBy; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getConsumedAt() { return consumedAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
}
