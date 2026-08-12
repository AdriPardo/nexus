package com.nexus.user.api;

import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import com.nexus.user.application.UserProfileApplicationService;
import com.nexus.user.application.command.UpdateMyProfileCommand;
import com.nexus.user.domain.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final UserProfileApplicationService userProfileApplicationService;

    public MeController(UserProfileApplicationService userProfileApplicationService) {
        this.userProfileApplicationService = userProfileApplicationService;
    }

    @GetMapping
    public MeResponse getMe(Authentication authentication) {
        return MeResponse.from(userProfileApplicationService.getMe(currentUserId(authentication)));
    }

    @PatchMapping
    public MeResponse updateMe(Authentication authentication, @Valid @RequestBody UpdateMeRequest request) {
        User user = userProfileApplicationService.updateMyProfile(new UpdateMyProfileCommand(
            currentUserId(authentication),
            request.username(),
            request.displayName(),
            request.avatarUrl(),
            request.birthDate(),
            request.countryCode(),
            request.timezone()
        ));
        return MeResponse.from(user);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(Authentication authentication) {
        userProfileApplicationService.deleteMyAccount(currentUserId(authentication));
    }

    private UUID currentUserId(Authentication authentication) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return principal.userId();
    }

    public record UpdateMeRequest(
        @NotBlank String username,
        @NotBlank String displayName,
        String avatarUrl,
        LocalDate birthDate,
        @Pattern(regexp = "^[A-Z]{2}$", message = "countryCode must be ISO-3166 alpha-2") String countryCode,
        @NotBlank String timezone
    ) {
    }

    public record MeResponse(
        UUID id,
        String email,
        String username,
        String displayName,
        String avatarUrl,
        LocalDate birthDate,
        String countryCode,
        String timezone,
        String status
    ) {
        static MeResponse from(User user) {
            return new MeResponse(
                user.id(),
                user.email(),
                user.username(),
                user.displayName(),
                user.avatarUrl(),
                user.birthDate(),
                user.countryCode(),
                user.timezone(),
                user.status().name()
            );
        }
    }
}
