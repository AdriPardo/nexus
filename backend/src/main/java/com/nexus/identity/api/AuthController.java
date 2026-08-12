package com.nexus.identity.api;

import com.nexus.identity.application.AuthApplicationService;
import com.nexus.identity.application.AuthTokens;
import com.nexus.identity.application.command.AuthenticateWithAppleCommand;
import com.nexus.identity.application.command.LogoutCommand;
import com.nexus.identity.application.command.RefreshSessionCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthApplicationService authApplicationService;

    public AuthController(AuthApplicationService authApplicationService) {
        this.authApplicationService = authApplicationService;
    }

    @PostMapping("/apple")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse authenticateWithApple(@Valid @RequestBody AppleAuthRequest request) {
        AuthTokens authTokens = authApplicationService.authenticateWithApple(
            new AuthenticateWithAppleCommand(request.identityToken(), request.deviceId(), request.deviceName())
        );
        return AuthResponse.from(authTokens);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        AuthTokens authTokens = authApplicationService.refresh(
            new RefreshSessionCommand(request.refreshToken(), request.deviceId())
        );
        return AuthResponse.from(authTokens);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody LogoutRequest request) {
        authApplicationService.logout(new LogoutCommand(request.refreshToken()));
    }

    public record AppleAuthRequest(
        @NotBlank String identityToken,
        @NotBlank String deviceId,
        @NotBlank String deviceName
    ) {
    }

    public record RefreshRequest(
        @NotBlank String refreshToken,
        @NotBlank String deviceId
    ) {
    }

    public record LogoutRequest(@NotBlank String refreshToken) {
    }

    public record AuthResponse(
        UUID userId,
        UUID sessionId,
        String accessToken,
        String refreshToken
    ) {
        static AuthResponse from(AuthTokens authTokens) {
            return new AuthResponse(
                authTokens.userId(),
                authTokens.sessionId(),
                authTokens.accessToken(),
                authTokens.refreshToken()
            );
        }
    }
}
