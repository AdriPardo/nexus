package com.nexus.shared.infrastructure.security;

import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import com.nexus.party.infrastructure.security.AuthenticatedGuest;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public final class SecurityActor {

    public record GameActor(UUID userId, UUID partyParticipantId) {

        public static GameActor user(UUID userId) {
            return new GameActor(userId, null);
        }

        public static GameActor guest(UUID partyParticipantId) {
            return new GameActor(null, partyParticipantId);
        }

        public UUID actorKey() {
            return userId != null ? userId : partyParticipantId;
        }
    }

    private SecurityActor() {
    }

    public static GameActor gameActor(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new DomainException("UNAUTHORIZED", "Authentication is required", HttpStatus.UNAUTHORIZED);
        }
        if (authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return GameActor.user(user.userId());
        }
        if (authentication.getPrincipal() instanceof AuthenticatedGuest guest) {
            return GameActor.guest(guest.participantId());
        }
        throw new DomainException("UNAUTHORIZED", "Authentication is required", HttpStatus.UNAUTHORIZED);
    }

    public static UUID registeredUserId(Authentication authentication) {
        GameActor actor = gameActor(authentication);
        if (actor.userId() == null) {
            throw new DomainException("REGISTERED_USER_REQUIRED", "Registered user is required", HttpStatus.FORBIDDEN);
        }
        return actor.userId();
    }

    public static boolean isGuest(Authentication authentication) {
        return authentication != null && authentication.getPrincipal() instanceof AuthenticatedGuest;
    }
}
