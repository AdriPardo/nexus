package com.nexus.game.api;

import com.nexus.content.domain.ContextType;
import com.nexus.game.application.GameApplicationService;
import com.nexus.game.application.command.CreateGameCommand;
import com.nexus.game.application.command.SubmitAnswerCommand;
import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameRoundStatus;
import com.nexus.game.domain.GameSession;
import com.nexus.game.domain.ResponseType;
import com.nexus.game.domain.resolution.RevealResult;
import com.nexus.shared.infrastructure.security.SecurityActor;
import com.nexus.shared.infrastructure.security.SecurityActor.GameActor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final GameApplicationService gameApplicationService;

    public GameController(GameApplicationService gameApplicationService) {
        this.gameApplicationService = gameApplicationService;
    }

    @PostMapping
    public GameResponse createGame(Authentication authentication, @Valid @RequestBody CreateGameRequest request) {
        GameSession session = gameApplicationService.createGame(new CreateGameCommand(
            SecurityActor.registeredUserId(authentication),
            request.contextType(),
            request.contextId(),
            request.gameMode(),
            request.packId(),
            request.participantUserIds() == null ? List.of() : request.participantUserIds()
        ));
        return GameResponse.from(session);
    }

    @GetMapping("/{gameId}")
    public GameResponse getGame(Authentication authentication, @PathVariable UUID gameId) {
        return GameResponse.from(gameApplicationService.getGame(gameId, actor(authentication)));
    }

    @PostMapping("/{gameId}/start")
    public GameResponse startGame(Authentication authentication, @PathVariable UUID gameId) {
        return GameResponse.from(gameApplicationService.startGame(gameId, actor(authentication)));
    }

    @PostMapping("/{gameId}/finish")
    public GameResponse finishGame(Authentication authentication, @PathVariable UUID gameId) {
        return GameResponse.from(gameApplicationService.finishGame(gameId, actor(authentication)));
    }

    @GetMapping("/{gameId}/round/current")
    public CurrentRoundResponse getCurrentRound(Authentication authentication, @PathVariable UUID gameId) {
        GameApplicationService.CurrentRoundView view = gameApplicationService.getCurrentRound(gameId, actor(authentication));
        return CurrentRoundResponse.from(view);
    }

    @PostMapping("/{gameId}/round/current/answers")
    public void submitAnswer(
        Authentication authentication,
        @PathVariable UUID gameId,
        @Valid @RequestBody SubmitAnswerRequest request
    ) {
        gameApplicationService.submitAnswer(new SubmitAnswerCommand(
            actor(authentication),
            gameId,
            request.responseType(),
            request.responseData()
        ));
    }

    @PostMapping("/{gameId}/round/current/reveal")
    public RevealResult revealCurrentRound(Authentication authentication, @PathVariable UUID gameId) {
        return gameApplicationService.revealCurrentRound(gameId, actor(authentication));
    }

    private GameActor actor(Authentication authentication) {
        return SecurityActor.gameActor(authentication);
    }

    public record CreateGameRequest(
        @NotNull ContextType contextType,
        @NotNull UUID contextId,
        @NotNull GameMode gameMode,
        @NotNull UUID packId,
        List<UUID> participantUserIds
    ) {
    }

    public record SubmitAnswerRequest(
        @NotNull ResponseType responseType,
        @NotNull String responseData
    ) {
    }

    public record GameResponse(
        UUID id,
        String contextType,
        UUID contextId,
        String gameMode,
        UUID packId,
        String status
    ) {
        static GameResponse from(GameSession session) {
            return new GameResponse(
                session.id(),
                session.contextType().name(),
                session.contextId(),
                session.gameMode().name(),
                session.packId(),
                session.status().name()
            );
        }
    }

    public record CurrentRoundResponse(
        UUID roundId,
        int roundNumber,
        GameRoundStatus status,
        UUID promptId,
        String promptText,
        String promptType,
        long submittedCount,
        int participantCount,
        List<SubmissionResponse> submissions,
        RevealResult reveal
    ) {
        static CurrentRoundResponse from(GameApplicationService.CurrentRoundView view) {
            return new CurrentRoundResponse(
                view.roundId(),
                view.roundNumber(),
                view.status(),
                view.promptId(),
                view.promptText(),
                view.promptType(),
                view.submittedCount(),
                view.participantCount(),
                view.submissions().stream()
                    .map(submission -> new SubmissionResponse(submission.participantId(), submission.displayName(), submission.submitted()))
                    .toList(),
                view.reveal()
            );
        }
    }

    public record SubmissionResponse(UUID participantId, String displayName, boolean submitted) {
    }
}
