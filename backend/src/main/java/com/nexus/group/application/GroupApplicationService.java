package com.nexus.group.application;

import com.nexus.group.domain.FriendGroup;
import com.nexus.group.domain.GroupAccessPolicy;
import com.nexus.group.domain.GroupMember;
import com.nexus.group.domain.GroupMemberRole;
import com.nexus.group.domain.GroupStatus;
import com.nexus.relationship.application.InviteRepository;
import com.nexus.relationship.domain.Invite;
import com.nexus.relationship.domain.InviteStatus;
import com.nexus.relationship.domain.InviteType;
import com.nexus.shared.application.AppProperties;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class GroupApplicationService {

    private static final Duration INVITE_TTL = Duration.ofDays(7);

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupAuthorizationService groupAuthorizationService;
    private final InviteRepository inviteRepository;
    private final AppProperties appProperties;
    private final ClockPort clockPort;

    public GroupApplicationService(
        GroupRepository groupRepository,
        GroupMemberRepository groupMemberRepository,
        GroupAuthorizationService groupAuthorizationService,
        InviteRepository inviteRepository,
        AppProperties appProperties,
        ClockPort clockPort
    ) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.groupAuthorizationService = groupAuthorizationService;
        this.inviteRepository = inviteRepository;
        this.appProperties = appProperties;
        this.clockPort = clockPort;
    }

    @Transactional
    public GroupView createGroup(UUID ownerId, String name, String avatarUrl) {
        var now = clockPort.now();
        FriendGroup group = groupRepository.save(new FriendGroup(
            UUID.randomUUID(),
            ownerId,
            name,
            avatarUrl,
            GroupStatus.ACTIVE,
            now,
            now
        ));

        groupMemberRepository.save(new GroupMember(
            UUID.randomUUID(),
            group.id(),
            ownerId,
            GroupMemberRole.OWNER,
            now
        ));

        return toView(group, List.of(memberView(ownerId, GroupMemberRole.OWNER, now)));
    }

    @Transactional(readOnly = true)
    public List<GroupView> listGroups(UUID userId) {
        return groupRepository.findByMemberUserId(userId)
            .stream()
            .map(group -> toView(group, membersForGroup(group.id())))
            .toList();
    }

    @Transactional(readOnly = true)
    public GroupView getGroup(UUID groupId, UUID userId) {
        FriendGroup group = groupAuthorizationService.requireMemberAccess(groupId, userId);
        return toView(group, membersForGroup(group.id()));
    }

    @Transactional
    public InviteView createInvite(UUID groupId, UUID userId) {
        FriendGroup group = groupAuthorizationService.requireMemberAccess(groupId, userId);
        GroupAccessPolicy.ensureOwner(userId, group);

        var now = clockPort.now();
        inviteRepository.findActiveByTarget(InviteType.GROUP, groupId)
            .ifPresent(existing -> inviteRepository.save(new Invite(
                existing.id(),
                existing.type(),
                existing.targetId(),
                existing.token(),
                existing.createdBy(),
                existing.expiresAt(),
                existing.maxUses(),
                existing.currentUses(),
                InviteStatus.REVOKED,
                existing.createdAt()
            )));

        Invite invite = inviteRepository.save(new Invite(
            UUID.randomUUID(),
            InviteType.GROUP,
            groupId,
            UUID.randomUUID().toString().replace("-", ""),
            userId,
            now.plus(INVITE_TTL),
            50,
            0,
            InviteStatus.ACTIVE,
            now
        ));

        return new InviteView(invite.token(), invite.expiresAt(), appProperties.baseUrl() + "/join/" + invite.token());
    }

    @Transactional
    public GroupView joinGroup(String token, UUID userId) {
        var now = clockPort.now();
        Invite invite = inviteRepository.findByToken(token)
            .orElseThrow(() -> new DomainException("INVITE_NOT_FOUND", "Invite was not found", HttpStatus.NOT_FOUND));

        if (!invite.isUsableAt(now)) {
            throw new DomainException("INVITE_NOT_VALID", "Invite is no longer valid", HttpStatus.GONE);
        }
        if (invite.type() != InviteType.GROUP) {
            throw new DomainException("INVITE_TYPE_MISMATCH", "Invite type is not supported here", HttpStatus.BAD_REQUEST);
        }

        FriendGroup group = groupRepository.findById(invite.targetId())
            .orElseThrow(() -> new DomainException("GROUP_NOT_FOUND", "Group was not found", HttpStatus.NOT_FOUND));

        if (group.status() != GroupStatus.ACTIVE) {
            throw new DomainException("GROUP_NOT_ACTIVE", "Group is not active", HttpStatus.GONE);
        }

        if (groupMemberRepository.findByGroupIdAndUserId(group.id(), userId).isPresent()) {
            throw new DomainException("ALREADY_GROUP_MEMBER", "User is already a group member", HttpStatus.CONFLICT);
        }

        groupMemberRepository.save(new GroupMember(
            UUID.randomUUID(),
            group.id(),
            userId,
            GroupMemberRole.MEMBER,
            now
        ));

        inviteRepository.save(new Invite(
            invite.id(),
            invite.type(),
            invite.targetId(),
            invite.token(),
            invite.createdBy(),
            invite.expiresAt(),
            invite.maxUses(),
            invite.currentUses() + 1,
            invite.currentUses() + 1 >= invite.maxUses() ? InviteStatus.EXHAUSTED : InviteStatus.ACTIVE,
            invite.createdAt()
        ));

        return toView(group, membersForGroup(group.id()));
    }

    @Transactional
    public void removeMember(UUID groupId, UUID actorUserId, UUID memberUserId) {
        FriendGroup group = groupAuthorizationService.requireMemberAccess(groupId, actorUserId);
        GroupMember target = groupMemberRepository.findByGroupIdAndUserId(groupId, memberUserId)
            .orElseThrow(() -> new DomainException("GROUP_MEMBER_NOT_FOUND", "Group member was not found", HttpStatus.NOT_FOUND));

        if (target.role() == GroupMemberRole.OWNER) {
            throw new DomainException("CANNOT_REMOVE_OWNER", "The group owner cannot be removed", HttpStatus.CONFLICT);
        }

        if (!group.ownerId().equals(actorUserId) && !actorUserId.equals(memberUserId)) {
            throw new DomainException("GROUP_OWNER_REQUIRED", "Only the group owner can remove other members", HttpStatus.FORBIDDEN);
        }

        groupMemberRepository.deleteByGroupIdAndUserId(groupId, memberUserId);
        groupRepository.save(new FriendGroup(
            group.id(),
            group.ownerId(),
            group.name(),
            group.avatarUrl(),
            group.status(),
            group.createdAt(),
            clockPort.now()
        ));
    }

    private List<MemberView> membersForGroup(UUID groupId) {
        return groupMemberRepository.findByGroupId(groupId)
            .stream()
            .map(member -> memberView(member.userId(), member.role(), member.joinedAt()))
            .toList();
    }

    private MemberView memberView(UUID userId, GroupMemberRole role, java.time.OffsetDateTime joinedAt) {
        return new MemberView(userId, role.name(), joinedAt);
    }

    private GroupView toView(FriendGroup group, List<MemberView> members) {
        return new GroupView(
            group.id(),
            group.ownerId(),
            group.name(),
            group.avatarUrl(),
            group.status().name(),
            members
        );
    }

    public record GroupView(
        UUID id,
        UUID ownerId,
        String name,
        String avatarUrl,
        String status,
        List<MemberView> members
    ) {
    }

    public record MemberView(UUID userId, String role, java.time.OffsetDateTime joinedAt) {
    }

    public record InviteView(String token, java.time.OffsetDateTime expiresAt, String joinUrl) {
    }
}
