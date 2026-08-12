package com.nexus.game.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "game_rounds")
public class GameRoundJpaEntity {

    @Id
    private UUID id;

    @Column(name = "game_session_id", nullable = false)
    private UUID gameSessionId;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @Column(name = "prompt_id", nullable = false)
    private UUID promptId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "revealed_at")
    private OffsetDateTime revealedAt;

    @Column(name = "resolution_data", columnDefinition = "jsonb")
    private String resolutionData;

    @Column(name = "reveal_data", columnDefinition = "jsonb")
    private String revealData;

    @Version
    private int version;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getGameSessionId() {
        return gameSessionId;
    }

    public void setGameSessionId(UUID gameSessionId) {
        this.gameSessionId = gameSessionId;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public UUID getPromptId() {
        return promptId;
    }

    public void setPromptId(UUID promptId) {
        this.promptId = promptId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(OffsetDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public OffsetDateTime getRevealedAt() {
        return revealedAt;
    }

    public void setRevealedAt(OffsetDateTime revealedAt) {
        this.revealedAt = revealedAt;
    }

    public String getResolutionData() {
        return resolutionData;
    }

    public void setResolutionData(String resolutionData) {
        this.resolutionData = resolutionData;
    }

    public String getRevealData() {
        return revealData;
    }

    public void setRevealData(String revealData) {
        this.revealData = revealData;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}
