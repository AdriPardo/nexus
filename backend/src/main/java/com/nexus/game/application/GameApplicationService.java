package com.nexus.game.application;

import com.nexus.analytics.application.BetaApplicationService;
import com.nexus.content.application.ContentPackRepository;
import com.nexus.content.application.PackPromptRepository;
import com.nexus.content.application.PromptRepository;
import com.nexus.content.domain.ContextType;
import com.nexus.content.domain.PackPrompt;
import com.nexus.content.domain.Prompt;
import com.nexus.game.application.command.CreateGameCommand;
import com.nexus.game.application.command.SubmitAnswerCommand;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.GameRound;
import com.nexus.game.domain.GameRoundStateMachine;
import com.nexus.game.domain.GameRoundStatus;
import com.nexus.game.domain.GameSession;
import com.nexus.game.domain.GameSessionStatus;
import com.nexus.game.domain.resolution.GameResolutionEngine;
import com.nexus.game.domain.resolution.RevealEngine;
import com.nexus.game.domain.resolution.RevealResult;
import com.nexus.game.domain.resolution.ResolutionResult;
import com.nexus.game.infrastructure.GameEngineConfiguration.GameJsonMapper;
import com.nexus.group.application.GroupAuthorizationService;
import com.nexus.party.application.PartyAuthorizationService;
import com.nexus.party.application.PartyParticipantRepository;
import com.nexus.party.domain.PartyParticipant;
import com.nexus.relationship.application.CoupleAuthorizationService;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import com.nexus.shared.infrastructure.security.SecurityActor.GameActor;
import com.nexus.user.application.UserRepository;
import com.nexus.user.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class GameApplicationService {

    private final GameSessionRepository gameSessionRepository;
    private final GameParticipantRepository gameParticipantRepository;
    private final GameRoundRepository gameRoundRepository;
    private final AnswerRepository answerRepository;
    private final PromptRepository promptRepository;
    private final PackPromptRepository packPromptRepository;
    private final ContentPackRepository contentPackRepository;
    private final CoupleAuthorizationService coupleAuthorizationService;
    private final GroupAuthorizationService groupAuthorizationService;
    private final PartyAuthorizationService partyAuthorizationService;
    private final PartyParticipantRepository partyParticipantRepository;
    private final BetaApplicationService betaApplicationService;
    private final UserRepository userRepository;
    private final GameResolutionEngine gameResolutionEngine;
    private final RevealEngine revealEngine;
    private final GameJsonMapper gameJsonMapper;
    private final ClockPort clockPort;

    public GameApplicationService(
        GameSessionRepository gameSessionRepository,
        GameParticipantRepository gameParticipantRepository,
        GameRoundRepository gameRoundRepository,
        AnswerRepository answerRepository,
        PromptRepository promptRepository,
        PackPromptRepository packPromptRepository,
        ContentPackRepository contentPackRepository,
        CoupleAuthorizationService coupleAuthorizationService,
        GroupAuthorizationService groupAuthorizationService,
        PartyAuthorizationService partyAuthorizationService,
        PartyParticipantRepository partyParticipantRepository,
        BetaApplicationService betaApplicationService,
        UserRepository userRepository,
        GameResolutionEngine gameResolutionEngine,
        RevealEngine revealEngine,
        GameJsonMapper gameJsonMapper,
        ClockPort clockPort
    ) {
        this.gameSessionRepository = gameSessionRepository;
        this.gameParticipantRepository = gameParticipantRepository;
        this.gameRoundRepository = gameRoundRepository;
        this.answerRepository = answerRepository;
        this.promptRepository = promptRepository;
        this.packPromptRepository = packPromptRepository;
        this.contentPackRepository = contentPackRepository;
        this.coupleAuthorizationService = coupleAuthorizationService;
        this.groupAuthorizationService = groupAuthorizationService;
        this.partyAuthorizationService = partyAuthorizationService;
        this.partyParticipantRepository = partyParticipantRepository;
        this.betaApplicationService = betaApplicationService;
        this.userRepository = userRepository;
        this.gameResolutionEngine = gameResolutionEngine;
        this.revealEngine = revealEngine;
        this.gameJsonMapper = gameJsonMapper;
        this.clockPort = clockPort;
    }

    @Transactional
    public GameSession createGame(CreateGameCommand command) {
        betaApplicationService.requireEnrollment(command.createdBy());
        validateContextAccess(GameActor.user(command.createdBy()), command.contextType(), command.contextId());

        contentPackRepository.findActivePackById(command.packId())
            .orElseThrow(() -> new DomainException("PACK_NOT_FOUND", "Pack was not found", HttpStatus.NOT_FOUND));

        var now = clockPort.now();
        GameSession session = gameSessionRepository.save(new GameSession(
            UUID.randomUUID(),
            command.contextType(),
            command.contextId(),
            command.gameMode(),
            command.packId(),
            GameSessionStatus.CREATED,
            null,
            null,
            command.createdBy(),
            now
        ));

        if (command.contextType() == ContextType.PARTY) {
            addPartyParticipants(session.id(), command.contextId(), now);
        } else {
            Set<UUID> participantUserIds = new LinkedHashSet<>(command.participantUserIds());
            participantUserIds.add(command.createdBy());
            for (UUID userId : participantUserIds) {
                User user = userRepository.findById(userId)
                    .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "Participant user was not found", HttpStatus.NOT_FOUND));
                gameParticipantRepository.save(new GameParticipant(
                    UUID.randomUUID(),
                    session.id(),
                    user.id(),
                    null,
                    user.displayName(),
                    now
                ));
            }
        }

        return session;
    }

    @Transactional
    public GameSession startGame(UUID sessionId, GameActor actor) {
        GameSession session = loadSession(sessionId);
        ensureParticipant(sessionId, actor);

        if (session.status() != GameSessionStatus.CREATED) {
            throw new DomainException("GAME_ALREADY_STARTED", "Game has already started", HttpStatus.CONFLICT);
        }

        PackPrompt firstPrompt = packPromptRepository.findByPackIdOrdered(session.packId())
            .stream()
            .findFirst()
            .orElseThrow(() -> new DomainException("PACK_EMPTY", "Pack has no prompts", HttpStatus.BAD_REQUEST));

        promptRepository.findActiveById(firstPrompt.promptId())
            .orElseThrow(() -> new DomainException("PROMPT_NOT_FOUND", "Prompt was not found", HttpStatus.NOT_FOUND));

        var now = clockPort.now();
        GameSession started = gameSessionRepository.save(new GameSession(
            session.id(),
            session.contextType(),
            session.contextId(),
            session.gameMode(),
            session.packId(),
            GameSessionStatus.ACTIVE,
            now,
            null,
            session.createdBy(),
            session.createdAt()
        ));

        gameRoundRepository.save(new GameRound(
            UUID.randomUUID(),
            session.id(),
            1,
            firstPrompt.promptId(),
            GameRoundStateMachine.startRound(GameRoundStatus.WAITING),
            now,
            null,
            null,
            null,
            0
        ));

        return started;
    }

    @Transactional
    public GameSession finishGame(UUID sessionId, GameActor actor) {
        GameSession session = loadSession(sessionId);
        ensureParticipant(sessionId, actor);

        if (session.status() != GameSessionStatus.ACTIVE) {
            throw new DomainException("GAME_NOT_ACTIVE", "Game is not active", HttpStatus.CONFLICT);
        }

        var now = clockPort.now();
        return gameSessionRepository.save(new GameSession(
            session.id(),
            session.contextType(),
            session.contextId(),
            session.gameMode(),
            session.packId(),
            GameSessionStatus.FINISHED,
            session.startedAt(),
            now,
            session.createdBy(),
            session.createdAt()
        ));
    }

    @Transactional(readOnly = true)
    public GameSession getGame(UUID sessionId, GameActor actor) {
        GameSession session = loadSession(sessionId);
        validateContextAccess(actor, session.contextType(), session.contextId());
        ensureParticipant(sessionId, actor);
        return session;
    }

    @Transactional(readOnly = true)
    public CurrentRoundView getCurrentRound(UUID sessionId, GameActor actor) {
        GameSession session = loadSession(sessionId);
        ensureParticipant(sessionId, actor);

        GameRound round = gameRoundRepository.findCurrentBySessionId(sessionId)
            .orElseThrow(() -> new DomainException("ROUND_NOT_FOUND", "Current round was not found", HttpStatus.NOT_FOUND));

        Prompt prompt = promptRepository.findActiveById(round.promptId())
            .orElseThrow(() -> new DomainException("PROMPT_NOT_FOUND", "Prompt was not found", HttpStatus.NOT_FOUND));

        List<GameParticipant> participants = gameParticipantRepository.findBySessionId(sessionId);
        long submittedCount = answerRepository.countByRoundId(round.id());

        List<ParticipantSubmissionView> submissions = new ArrayList<>();
        for (GameParticipant participant : participants) {
            boolean submitted = answerRepository.findByRoundIdAndParticipantId(round.id(), participant.id()).isPresent();
            submissions.add(new ParticipantSubmissionView(participant.id(), participant.displayName(), submitted));
        }

        RevealResult reveal = null;
        if (round.status() == GameRoundStatus.REVEALED && round.revealData() != null) {
            reveal = gameJsonMapper.readReveal(round.revealData());
        }

        return new CurrentRoundView(
            round.id(),
            round.roundNumber(),
            round.status(),
            prompt.id(),
            prompt.text(),
            prompt.type().name(),
            submittedCount,
            participants.size(),
            submissions,
            reveal
        );
    }

    @Transactional
    public void submitAnswer(SubmitAnswerCommand command) {
        GameSession session = loadSession(command.gameSessionId());
        GameParticipant participant = ensureParticipant(command.gameSessionId(), command.actor());

        GameRound round = gameRoundRepository.findCurrentBySessionId(command.gameSessionId())
            .orElseThrow(() -> new DomainException("ROUND_NOT_FOUND", "Current round was not found", HttpStatus.NOT_FOUND));

        if (round.status() != GameRoundStatus.ANSWERING) {
            throw new DomainException("ROUND_NOT_ACCEPTING_ANSWERS", "Round is not accepting answers", HttpStatus.CONFLICT);
        }

        if (answerRepository.findByRoundIdAndParticipantId(round.id(), participant.id()).isPresent()) {
            throw new DomainException("ANSWER_ALREADY_SUBMITTED", "Answer was already submitted", HttpStatus.CONFLICT);
        }

        answerRepository.save(new Answer(
            UUID.randomUUID(),
            round.id(),
            round.promptId(),
            participant.id(),
            command.responseType(),
            command.responseData(),
            clockPort.now()
        ));

        List<GameParticipant> participants = gameParticipantRepository.findBySessionId(session.id());
        long answerCount = answerRepository.countByRoundId(round.id());
        if (answerCount >= participants.size()) {
            gameRoundRepository.save(new GameRound(
                round.id(),
                round.gameSessionId(),
                round.roundNumber(),
                round.promptId(),
                GameRoundStateMachine.markReadyToReveal(round.status()),
                round.startedAt(),
                round.revealedAt(),
                round.resolutionData(),
                round.revealData(),
                round.version()
            ));
        }
    }

    @Transactional
    public RevealResult revealCurrentRound(UUID sessionId, GameActor actor) {
        GameSession session = loadSession(sessionId);
        ensureParticipant(sessionId, actor);

        GameRound round = gameRoundRepository.findCurrentBySessionId(sessionId)
            .orElseThrow(() -> new DomainException("ROUND_NOT_FOUND", "Current round was not found", HttpStatus.NOT_FOUND));

        if (round.status() != GameRoundStatus.READY_TO_REVEAL) {
            throw new DomainException("ROUND_NOT_READY", "The round cannot be revealed yet", HttpStatus.CONFLICT);
        }

        Prompt prompt = promptRepository.findActiveById(round.promptId())
            .orElseThrow(() -> new DomainException("PROMPT_NOT_FOUND", "Prompt was not found", HttpStatus.NOT_FOUND));

        List<GameParticipant> participants = gameParticipantRepository.findBySessionId(sessionId);
        List<Answer> answers = answerRepository.findByRoundId(round.id());

        ResolutionResult resolution = gameResolutionEngine.resolve(session.gameMode(), prompt, participants, answers);
        RevealResult reveal = revealEngine.buildReveal(session.gameMode(), GameRoundStatus.READY_TO_REVEAL, resolution);

        gameRoundRepository.save(new GameRound(
            round.id(),
            round.gameSessionId(),
            round.roundNumber(),
            round.promptId(),
            GameRoundStateMachine.reveal(round.status()),
            round.startedAt(),
            clockPort.now(),
            gameJsonMapper.writeResolution(resolution),
            gameJsonMapper.writeReveal(reveal),
            round.version()
        ));

        return reveal;
    }

    private void addPartyParticipants(UUID sessionId, UUID roomId, java.time.OffsetDateTime now) {
        List<PartyParticipant> partyParticipants = partyParticipantRepository.findByRoomId(roomId);
        if (partyParticipants.isEmpty()) {
            throw new DomainException("PARTY_EMPTY", "Party has no participants", HttpStatus.BAD_REQUEST);
        }
        for (PartyParticipant partyParticipant : partyParticipants) {
            gameParticipantRepository.save(new GameParticipant(
                UUID.randomUUID(),
                sessionId,
                partyParticipant.userId(),
                partyParticipant.id(),
                partyParticipant.displayName(),
                now
            ));
        }
    }

    private GameSession loadSession(UUID sessionId) {
        return gameSessionRepository.findById(sessionId)
            .orElseThrow(() -> new DomainException("GAME_NOT_FOUND", "Game was not found", HttpStatus.NOT_FOUND));
    }

    private GameParticipant ensureParticipant(UUID sessionId, GameActor actor) {
        if (actor.userId() != null) {
            return gameParticipantRepository.findBySessionIdAndUserId(sessionId, actor.userId())
                .orElseThrow(() -> new DomainException("NOT_A_PARTICIPANT", "User is not a participant in this game", HttpStatus.FORBIDDEN));
        }
        return gameParticipantRepository.findBySessionIdAndPartyParticipantId(sessionId, actor.partyParticipantId())
            .orElseThrow(() -> new DomainException("NOT_A_PARTICIPANT", "Guest is not a participant in this game", HttpStatus.FORBIDDEN));
    }

    private void validateContextAccess(GameActor actor, ContextType contextType, UUID contextId) {
        if (contextType == ContextType.COUPLE) {
            coupleAuthorizationService.ensureActiveCoupleContext(contextId, actor.userId());
        }
        if (contextType == ContextType.GROUP) {
            groupAuthorizationService.ensureActiveGroupContext(contextId, actor.userId());
        }
        if (contextType == ContextType.PARTY) {
            partyAuthorizationService.ensureActivePartyContext(contextId, actor);
        }
    }

    public record CurrentRoundView(
        UUID roundId,
        int roundNumber,
        GameRoundStatus status,
        UUID promptId,
        String promptText,
        String promptType,
        long submittedCount,
        int participantCount,
        List<ParticipantSubmissionView> submissions,
        RevealResult reveal
    ) {
    }

    public record ParticipantSubmissionView(
        UUID participantId,
        String displayName,
        boolean submitted
    ) {
    }
}
