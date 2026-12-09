package com.agentgate.admin.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "admin_accounts")
public class AdminAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "admin_account_roles",
        joinColumns = @JoinColumn(name = "admin_account_id")
    )
    @Column(name = "role", nullable = false, length = 40)
    private Set<String> roles = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected AdminAccount() {
    }

    public AdminAccount(
            String username,
            String email,
            String fullName,
            String passwordHash) {

        this.username = normalizeUsername(username);
        this.email = normalizeEmail(email);
        this.fullName = requireText(fullName, "Full name");
        this.passwordHash = requireText(passwordHash, "Password hash");
        this.active = true;

        this.roles.add("ROLE_ADMIN");
        this.roles.add("ROLE_APPROVER");
    }

    @PrePersist
    void beforeInsert() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void beforeUpdate() {
        updatedAt = Instant.now();
    }

    public static String normalizeUsername(String value) {
        String normalized = requireText(value, "Username").toLowerCase();

        if (!normalized.matches("[a-z0-9._-]{3,100}")) {
            throw new IllegalArgumentException(
                "Username must contain 3-100 lowercase letters, digits, dots, underscores or hyphens.");
        }

        return normalized;
    }

    public static String normalizeEmail(String value) {
        String normalized = requireText(value, "Email").toLowerCase();

        if (normalized.length() > 254 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("A valid email address is required.");
        }

        return normalized;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }
    public Set<String> getRoles() { return Set.copyOf(roles); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }

    public void setActive(boolean active) {
        this.active = active;
    }
}
