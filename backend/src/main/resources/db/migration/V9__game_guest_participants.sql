ALTER TABLE game_participants
    ALTER COLUMN user_id DROP NOT NULL;

ALTER TABLE game_participants
    ADD COLUMN party_participant_id UUID REFERENCES party_participants(id);

CREATE UNIQUE INDEX uq_game_participants_session_user
    ON game_participants (game_session_id, user_id)
    WHERE user_id IS NOT NULL;

CREATE UNIQUE INDEX uq_game_participants_session_party_participant
    ON game_participants (game_session_id, party_participant_id)
    WHERE party_participant_id IS NOT NULL;

ALTER TABLE game_participants
    DROP CONSTRAINT IF EXISTS game_participants_game_session_id_user_id_key;
