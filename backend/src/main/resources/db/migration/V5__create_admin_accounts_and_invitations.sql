CREATE TABLE admin_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT uq_admin_accounts_username UNIQUE (username),
    CONSTRAINT uq_admin_accounts_email UNIQUE (email),
    CONSTRAINT ck_admin_accounts_username_lower
        CHECK (username = lower(username)),
    CONSTRAINT ck_admin_accounts_email_lower
        CHECK (email = lower(email)),
    CONSTRAINT ck_admin_accounts_username_format
        CHECK (username ~ '^[a-z0-9._-]{3,100}$')
);

CREATE TABLE admin_account_roles (
    admin_account_id UUID NOT NULL
        REFERENCES admin_accounts(id) ON DELETE CASCADE,
    role VARCHAR(40) NOT NULL,

    CONSTRAINT pk_admin_account_roles
        PRIMARY KEY (admin_account_id, role),
    CONSTRAINT ck_admin_account_roles_allowed
        CHECK (role IN ('ROLE_ADMIN', 'ROLE_APPROVER'))
);

CREATE TABLE admin_invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(254) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    invited_by VARCHAR(100) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT uq_admin_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_admin_invitations_invited_by
        FOREIGN KEY (invited_by)
        REFERENCES admin_accounts(username)
        ON DELETE RESTRICT,
    CONSTRAINT ck_admin_invitations_email_lower
        CHECK (email = lower(email)),
    CONSTRAINT ck_admin_invitations_token_hash
        CHECK (token_hash ~ '^[a-f0-9]{64}$'),
    CONSTRAINT ck_admin_invitations_expiry
        CHECK (expires_at > created_at),
    CONSTRAINT ck_admin_invitations_state
        CHECK (NOT (consumed_at IS NOT NULL AND revoked_at IS NOT NULL))
);

CREATE INDEX idx_admin_invitations_email
    ON admin_invitations(email);

CREATE INDEX idx_admin_invitations_expires_at
    ON admin_invitations(expires_at);

CREATE INDEX idx_admin_invitations_invited_by
    ON admin_invitations(invited_by);

CREATE INDEX idx_admin_accounts_active
    ON admin_accounts(active);
