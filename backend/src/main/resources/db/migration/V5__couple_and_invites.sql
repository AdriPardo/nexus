CREATE TABLE relationships (
    id UUID PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE relationship_participants (
    id UUID PRIMARY KEY,
    relationship_id UUID NOT NULL REFERENCES relationships(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    joined_at TIMESTAMPTZ NOT NULL,
    UNIQUE (relationship_id, user_id)
);

CREATE UNIQUE INDEX uq_relationship_participants_user_active_couple
    ON relationship_participants (user_id, relationship_id);

CREATE INDEX idx_relationship_participants_user_id ON relationship_participants (user_id);

CREATE TABLE invites (
    id UUID PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    target_id UUID NOT NULL,
    token VARCHAR(128) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    expires_at TIMESTAMPTZ NOT NULL,
    max_uses INTEGER NOT NULL,
    current_uses INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_invites_token ON invites (token);
CREATE INDEX idx_invites_target ON invites (type, target_id);
