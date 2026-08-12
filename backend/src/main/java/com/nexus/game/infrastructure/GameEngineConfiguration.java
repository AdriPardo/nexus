package com.nexus.game.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.game.domain.mode.DirectQuestionModeStrategy;
import com.nexus.game.domain.mode.GameModeResolver;
import com.nexus.game.domain.mode.GroupVoteModeStrategy;
import com.nexus.game.domain.mode.PredictionModeStrategy;
import com.nexus.game.domain.mode.SecretMatchModeStrategy;
import com.nexus.game.domain.resolution.GameResolutionEngine;
import com.nexus.game.domain.resolution.RevealEngine;
import com.nexus.game.domain.resolution.RevealResult;
import com.nexus.game.domain.resolution.ResolutionResult;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameEngineConfiguration {

    @Bean
    GameModeResolver gameModeResolver() {
        return new GameModeResolver(java.util.List.of(
            new DirectQuestionModeStrategy(),
            new PredictionModeStrategy(),
            new GroupVoteModeStrategy(),
            new SecretMatchModeStrategy()
        ));
    }

    @Bean
    GameResolutionEngine gameResolutionEngine(GameModeResolver gameModeResolver) {
        return new GameResolutionEngine(gameModeResolver);
    }

    @Bean
    RevealEngine revealEngine() {
        return new RevealEngine();
    }

    @Bean
    GameJsonMapper gameJsonMapper(ObjectMapper objectMapper) {
        return new GameJsonMapper(objectMapper);
    }

    public static final class GameJsonMapper {

        private final ObjectMapper objectMapper;

        public GameJsonMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        public String writeResolution(ResolutionResult resolution) {
            return write(resolution);
        }

        public String writeReveal(RevealResult reveal) {
            return write(reveal);
        }

        public RevealResult readReveal(String json) {
            try {
                return objectMapper.readValue(json, RevealResult.class);
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException("Invalid reveal payload", exception);
            }
        }

        private String write(Object value) {
            try {
                return objectMapper.writeValueAsString(value);
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException("Could not serialize game payload", exception);
            }
        }
    }
}
