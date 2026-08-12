package com.nexus.relationship.api;

import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import com.nexus.relationship.application.CoupleApplicationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/couples")
public class CoupleController {

    private final CoupleApplicationService coupleApplicationService;

    public CoupleController(CoupleApplicationService coupleApplicationService) {
        this.coupleApplicationService = coupleApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CoupleResponse createCouple(Authentication authentication) {
        return CoupleResponse.from(coupleApplicationService.createCouple(currentUserId(authentication)));
    }

    @GetMapping("/current")
    public CoupleResponse getCurrentCouple(Authentication authentication) {
        return CoupleResponse.from(coupleApplicationService.getCurrentCouple(currentUserId(authentication)));
    }

    @PostMapping("/{coupleId}/invite")
    public InviteResponse createInvite(Authentication authentication, @PathVariable UUID coupleId) {
        CoupleApplicationService.InviteView invite = coupleApplicationService.createInvite(coupleId, currentUserId(authentication));
        return new InviteResponse(invite.token(), invite.expiresAt(), invite.joinUrl());
    }

    @PostMapping("/join")
    public CoupleResponse joinCouple(Authentication authentication, @RequestBody JoinCoupleRequest request) {
        return CoupleResponse.from(coupleApplicationService.joinCouple(request.token(), currentUserId(authentication)));
    }

    @DeleteMapping("/{coupleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void endCouple(Authentication authentication, @PathVariable UUID coupleId) {
        coupleApplicationService.endCouple(coupleId, currentUserId(authentication));
    }

    private UUID currentUserId(Authentication authentication) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return principal.userId();
    }

    public record JoinCoupleRequest(@NotBlank String token) {
    }

    public record CoupleResponse(UUID id, String status, List<UUID> participantUserIds) {
        static CoupleResponse from(CoupleApplicationService.CoupleView view) {
            return new CoupleResponse(view.id(), view.status(), view.participantUserIds());
        }
    }

    public record InviteResponse(String token, OffsetDateTime expiresAt, String joinUrl) {
    }
}
