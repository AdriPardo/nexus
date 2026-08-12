package com.nexus.party.api;

import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import com.nexus.party.application.PartyApplicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/parties")
public class PartyController {

    private final PartyApplicationService partyApplicationService;

    public PartyController(PartyApplicationService partyApplicationService) {
        this.partyApplicationService = partyApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartyResponse createParty(Authentication authentication, @Valid @RequestBody CreatePartyRequest request) {
        return PartyResponse.from(partyApplicationService.createParty(currentUserId(authentication), request.name()));
    }

    @PostMapping("/join")
    public JoinPartyResponse joinParty(Authentication authentication, @Valid @RequestBody JoinPartyRequest request) {
        UUID userId = authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user
            ? user.userId()
            : null;
        PartyApplicationService.JoinPartyResult result = partyApplicationService.joinByCode(
            request.code(),
            request.displayName(),
            userId
        );
        return new JoinPartyResponse(PartyResponse.from(result.party()), result.guestSessionToken());
    }

    @GetMapping("/{partyId}")
    public PartyResponse getParty(Authentication authentication, @PathVariable UUID partyId) {
        return PartyResponse.from(partyApplicationService.getParty(partyId, authentication));
    }

    @PostMapping("/{partyId}/start")
    public PartyResponse startParty(Authentication authentication, @PathVariable UUID partyId) {
        return PartyResponse.from(partyApplicationService.startParty(partyId, currentUserId(authentication)));
    }

    @PostMapping("/{partyId}/finish")
    public PartyResponse finishParty(Authentication authentication, @PathVariable UUID partyId) {
        return PartyResponse.from(partyApplicationService.finishParty(partyId, currentUserId(authentication)));
    }

    private UUID currentUserId(Authentication authentication) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return principal.userId();
    }

    public record CreatePartyRequest(@NotBlank String name) {
    }

    public record JoinPartyRequest(@NotBlank String code, @NotBlank String displayName) {
    }

    public record PartyResponse(
        UUID id,
        UUID hostUserId,
        String name,
        String code,
        String status,
        OffsetDateTime expiresAt,
        String inviteLink,
        List<ParticipantResponse> participants
    ) {
        static PartyResponse from(PartyApplicationService.PartyView view) {
            return new PartyResponse(
                view.id(),
                view.hostUserId(),
                view.name(),
                view.code(),
                view.status(),
                view.expiresAt(),
                view.inviteLink(),
                view.participants().stream()
                    .map(participant -> new ParticipantResponse(
                        participant.id(),
                        participant.displayName(),
                        participant.registered(),
                        participant.joinedAt()
                    ))
                    .toList()
            );
        }
    }

    public record ParticipantResponse(UUID id, String displayName, boolean registered, OffsetDateTime joinedAt) {
    }

    public record JoinPartyResponse(PartyResponse party, String guestSessionToken) {
    }
}
