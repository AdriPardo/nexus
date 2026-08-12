package com.nexus.content.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "pack_prompts")
@IdClass(PackPromptJpaEntity.PackPromptId.class)
public class PackPromptJpaEntity {

    @Id
    @Column(name = "pack_id")
    private UUID packId;

    @Id
    @Column(name = "prompt_id")
    private UUID promptId;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private int weight;

    public UUID getPackId() {
        return packId;
    }

    public void setPackId(UUID packId) {
        this.packId = packId;
    }

    public UUID getPromptId() {
        return promptId;
    }

    public void setPromptId(UUID promptId) {
        this.promptId = promptId;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public static class PackPromptId implements Serializable {
        private UUID packId;
        private UUID promptId;

        public UUID getPackId() {
            return packId;
        }

        public void setPackId(UUID packId) {
            this.packId = packId;
        }

        public UUID getPromptId() {
            return promptId;
        }

        public void setPromptId(UUID promptId) {
            this.promptId = promptId;
        }
    }
}
