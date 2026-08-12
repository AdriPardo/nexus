package com.nexus.party.infrastructure.security;

import java.util.UUID;

public record AuthenticatedGuest(UUID roomId, UUID participantId, UUID guestId) {
}
