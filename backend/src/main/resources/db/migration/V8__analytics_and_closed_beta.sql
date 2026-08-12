CREATE TABLE analytics_events (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    event_name VARCHAR(120) NOT NULL,
    properties JSONB NOT NULL DEFAULT '{}',
    platform VARCHAR(20),
    app_version VARCHAR(40),
    occurred_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_analytics_events_user_id ON analytics_events (user_id);
CREATE INDEX idx_analytics_events_event_name ON analytics_events (event_name);
CREATE INDEX idx_analytics_events_occurred_at ON analytics_events (occurred_at);

CREATE TABLE beta_invite_codes (
    id UUID PRIMARY KEY,
    code VARCHAR(32) NOT NULL,
    max_uses INT NOT NULL,
    used_count INT NOT NULL DEFAULT 0,
    expires_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_beta_invite_codes_code ON beta_invite_codes (UPPER(code));

CREATE TABLE beta_enrollments (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    invite_code_id UUID REFERENCES beta_invite_codes(id),
    source VARCHAR(30) NOT NULL,
    enrolled_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_beta_enrollments_user_id ON beta_enrollments (user_id);

INSERT INTO beta_invite_codes (id, code, max_uses, used_count, expires_at, status, created_at)
VALUES (
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
    'NEXUS2026',
    1000,
    0,
    NULL,
    'ACTIVE',
    TIMESTAMPTZ '2026-08-12T00:00:00Z'
);
