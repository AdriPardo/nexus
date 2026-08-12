package com.nexus.analytics.api;

import com.nexus.analytics.application.BetaApplicationService;
import com.nexus.analytics.application.command.RedeemBetaInviteCommand;
import com.nexus.shared.infrastructure.security.SecurityActor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/beta")
public class BetaController {

    private final BetaApplicationService betaApplicationService;

    public BetaController(BetaApplicationService betaApplicationService) {
        this.betaApplicationService = betaApplicationService;
    }

    @GetMapping("/status")
    public BetaStatusResponse getStatus(Authentication authentication) {
        return BetaStatusResponse.from(
            betaApplicationService.getStatus(SecurityActor.registeredUserId(authentication))
        );
    }

    @PostMapping("/redeem")
    public BetaStatusResponse redeem(Authentication authentication, @Valid @RequestBody RedeemBetaRequest request) {
        return BetaStatusResponse.from(
            betaApplicationService.redeemInvite(new RedeemBetaInviteCommand(
                SecurityActor.registeredUserId(authentication),
                request.code()
            ))
        );
    }

    public record RedeemBetaRequest(
        @NotBlank String code
    ) {
    }

    public record BetaStatusResponse(
        boolean closedBetaEnabled,
        boolean requireEnrollment,
        boolean enrolled
    ) {
        static BetaStatusResponse from(BetaApplicationService.BetaStatusView view) {
            return new BetaStatusResponse(
                view.closedBetaEnabled(),
                view.requireEnrollment(),
                view.enrolled()
            );
        }
    }
}
