package com.nexus.group.api;

import com.nexus.group.application.GroupApplicationService;
import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/groups")
public class GroupController {

    private final GroupApplicationService groupApplicationService;

    public GroupController(GroupApplicationService groupApplicationService) {
        this.groupApplicationService = groupApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(Authentication authentication, @Valid @RequestBody CreateGroupRequest request) {
        return GroupResponse.from(groupApplicationService.createGroup(
            currentUserId(authentication),
            request.name(),
            request.avatarUrl()
        ));
    }

    @GetMapping
    public List<GroupResponse> listGroups(Authentication authentication) {
        return groupApplicationService.listGroups(currentUserId(authentication))
            .stream()
            .map(GroupResponse::from)
            .toList();
    }

    @GetMapping("/{groupId}")
    public GroupResponse getGroup(Authentication authentication, @PathVariable UUID groupId) {
        return GroupResponse.from(groupApplicationService.getGroup(groupId, currentUserId(authentication)));
    }

    @PostMapping("/{groupId}/invites")
    public InviteResponse createInvite(Authentication authentication, @PathVariable UUID groupId) {
        GroupApplicationService.InviteView invite = groupApplicationService.createInvite(groupId, currentUserId(authentication));
        return new InviteResponse(invite.token(), invite.expiresAt(), invite.joinUrl());
    }

    @PostMapping("/join")
    public GroupResponse joinGroup(Authentication authentication, @Valid @RequestBody JoinGroupRequest request) {
        return GroupResponse.from(groupApplicationService.joinGroup(request.token(), currentUserId(authentication)));
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
        Authentication authentication,
        @PathVariable UUID groupId,
        @PathVariable UUID userId
    ) {
        groupApplicationService.removeMember(groupId, currentUserId(authentication), userId);
    }

    private UUID currentUserId(Authentication authentication) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return principal.userId();
    }

    public record CreateGroupRequest(@NotBlank String name, String avatarUrl) {
    }

    public record JoinGroupRequest(@NotBlank String token) {
    }

    public record GroupResponse(
        UUID id,
        UUID ownerId,
        String name,
        String avatarUrl,
        String status,
        List<MemberResponse> members
    ) {
        static GroupResponse from(GroupApplicationService.GroupView view) {
            return new GroupResponse(
                view.id(),
                view.ownerId(),
                view.name(),
                view.avatarUrl(),
                view.status(),
                view.members().stream()
                    .map(member -> new MemberResponse(member.userId(), member.role(), member.joinedAt()))
                    .toList()
            );
        }
    }

    public record MemberResponse(UUID userId, String role, OffsetDateTime joinedAt) {
    }

    public record InviteResponse(String token, OffsetDateTime expiresAt, String joinUrl) {
    }
}
