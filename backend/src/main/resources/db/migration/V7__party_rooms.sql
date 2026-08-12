CREATE TABLE party_rooms (
    id UUID PRIMARY KEY,
    host_user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(120) NOT NULL,
    code VARCHAR(12) NOT NULL,
    status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_party_rooms_code ON party_rooms (code);

CREATE TABLE party_participants (
    id UUID PRIMARY KEY,
    room_id UUID NOT NULL REFERENCES party_rooms(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id),
    guest_id UUID,
    display_name VARCHAR(80) NOT NULL,
    joined_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_party_participant_identity CHECK (
        (user_id IS NOT NULL AND guest_id IS NULL)
        OR (user_id IS NULL AND guest_id IS NOT NULL)
    )
);

CREATE INDEX idx_party_participants_room_id ON party_participants (room_id);
CREATE UNIQUE INDEX uq_party_participants_room_user ON party_participants (room_id, user_id) WHERE user_id IS NOT NULL;
CREATE UNIQUE INDEX uq_party_participants_room_guest ON party_participants (room_id, guest_id) WHERE guest_id IS NOT NULL;

CREATE TABLE party_guest_sessions (
    id UUID PRIMARY KEY,
    room_id UUID NOT NULL REFERENCES party_rooms(id) ON DELETE CASCADE,
    participant_id UUID NOT NULL REFERENCES party_participants(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_party_guest_sessions_token_hash ON party_guest_sessions (token_hash);
