CREATE TABLE game_sessions (
    id UUID PRIMARY KEY,
    context_type VARCHAR(20) NOT NULL,
    context_id UUID NOT NULL,
    game_mode VARCHAR(40) NOT NULL,
    pack_id UUID NOT NULL REFERENCES content_packs(id),
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_game_sessions_context ON game_sessions (context_type, context_id);

CREATE TABLE game_participants (
    id UUID PRIMARY KEY,
    game_session_id UUID NOT NULL REFERENCES game_sessions(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    display_name VARCHAR(80) NOT NULL,
    joined_at TIMESTAMPTZ NOT NULL,
    UNIQUE (game_session_id, user_id)
);

CREATE TABLE game_rounds (
    id UUID PRIMARY KEY,
    game_session_id UUID NOT NULL REFERENCES game_sessions(id) ON DELETE CASCADE,
    round_number INTEGER NOT NULL,
    prompt_id UUID NOT NULL REFERENCES prompts(id),
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMPTZ,
    revealed_at TIMESTAMPTZ,
    resolution_data JSONB,
    reveal_data JSONB,
    version INTEGER NOT NULL DEFAULT 0,
    UNIQUE (game_session_id, round_number)
);

CREATE TABLE answers (
    id UUID PRIMARY KEY,
    round_id UUID NOT NULL REFERENCES game_rounds(id) ON DELETE CASCADE,
    prompt_id UUID NOT NULL REFERENCES prompts(id),
    participant_id UUID NOT NULL REFERENCES game_participants(id),
    response_type VARCHAR(40) NOT NULL,
    response_data JSONB NOT NULL,
    submitted_at TIMESTAMPTZ NOT NULL,
    UNIQUE (round_id, participant_id)
);

CREATE INDEX idx_answers_round_id ON answers (round_id);
