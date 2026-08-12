package com.nexus.relationship.application;

import com.nexus.relationship.domain.CoupleRelationshipPolicy;
import com.nexus.relationship.domain.Invite;
import com.nexus.relationship.domain.InviteStatus;
import com.nexus.relationship.domain.InviteType;
import com.nexus.relationship.domain.Relationship;
import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;
import com.nexus.relationship.domain.RelationshipType;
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
public class CoupleApplicationService {

    private static final Duration INVITE_TTL = Duration.ofDays(7);

    private final RelationshipRepository relationshipRepository;
    private final RelationshipParticipantRepository participantRepository;
    private final InviteRepository inviteRepository;
    private final CoupleAuthorizationService coupleAuthorizationService;
    private final AppProperties appProperties;
    private final ClockPort clockPort;

    public CoupleApplicationService(
        RelationshipRepository relationshipRepository,
        RelationshipParticipantRepository participantRepository,
        InviteRepository inviteRepository,
        CoupleAuthorizationService coupleAuthorizationService,
        AppProperties appProperties,
        ClockPort clockPort
    ) {
        this.relationshipRepository = relationshipRepository;
        this.participantRepository = participantRepository;
        this.inviteRepository = inviteRepository;
        this.coupleAuthorizationService = coupleAuthorizationService;
        this.appProperties = appProperties;
        this.clockPort = clockPort;
    }

    @Transactional
    public CoupleView createCouple(UUID userId) {
        List<RelationshipParticipant> existing = participantRepository.findByUserIdAndRelationshipStatuses(
            userId,
            List.of(RelationshipStatus.PENDING, RelationshipStatus.ACTIVE)
        );
        CoupleRelationshipPolicy.ensureCanCreate(userId, existing);

        var now = clockPort.now();
        Relationship relationship = relationshipRepository.save(new Relationship(
            UUID.randomUUID(),
            RelationshipType.COUPLE,
            RelationshipStatus.PENDING,
            now,
            now
        ));

        participantRepository.save(new RelationshipParticipant(
            UUID.randomUUID(),
            relationship.id(),
            userId,
            now
        ));

        return toView(relationship, List.of(userId));
    }

    @Transactional(readOnly = true)
    public CoupleView getCurrentCouple(UUID userId) {
        Relationship relationship = relationshipRepository.findActiveOrPendingCoupleForUser(userId)
            .orElseThrow(() -> new DomainException("COUPLE_NOT_FOUND", "No current couple found", HttpStatus.NOT_FOUND));

        coupleAuthorizationService.requireParticipantAccess(relationship.id(), userId);
        List<UUID> participantUserIds = participantRepository.findByRelationshipId(relationship.id())
            .stream()
            .map(RelationshipParticipant::userId)
            .toList();

        return toView(relationship, participantUserIds);
    }

    @Transactional
    public InviteView createInvite(UUID relationshipId, UUID userId) {
        Relationship relationship = coupleAuthorizationService.requireParticipantAccess(relationshipId, userId);
        if (relationship.status() == RelationshipStatus.ENDED) {
            throw new DomainException("COUPLE_ENDED", "Couple has ended", HttpStatus.CONFLICT);
        }

        var now = clockPort.now();
        inviteRepository.findActiveByTarget(InviteType.COUPLE, relationshipId)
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
            InviteType.COUPLE,
            relationshipId,
            UUID.randomUUID().toString().replace("-", ""),
            userId,
            now.plus(INVITE_TTL),
            1,
            0,
            InviteStatus.ACTIVE,
            now
        ));

        return new InviteView(invite.token(), invite.expiresAt(), appProperties.baseUrl() + "/join/" + invite.token());
    }

    @Transactional
    public CoupleView joinCouple(String token, UUID userId) {
        var now = clockPort.now();
        Invite invite = inviteRepository.findByToken(token)
            .orElseThrow(() -> new DomainException("INVITE_NOT_FOUND", "Invite was not found", HttpStatus.NOT_FOUND));

        if (!invite.isUsableAt(now)) {
            throw new DomainException("INVITE_NOT_VALID", "Invite is no longer valid", HttpStatus.GONE);
        }
        if (invite.type() != InviteType.COUPLE) {
            throw new DomainException("INVITE_TYPE_MISMATCH", "Invite type is not supported here", HttpStatus.BAD_REQUEST);
        }

        Relationship relationship = relationshipRepository.findById(invite.targetId())
            .orElseThrow(() -> new DomainException("COUPLE_NOT_FOUND", "Couple was not found", HttpStatus.NOT_FOUND));

        if (relationship.status() != RelationshipStatus.PENDING) {
            throw new DomainException("COUPLE_NOT_JOINABLE", "Couple cannot be joined", HttpStatus.CONFLICT);
        }

        List<RelationshipParticipant> existingForUser = participantRepository.findByUserIdAndRelationshipStatuses(
            userId,
            List.of(RelationshipStatus.PENDING, RelationshipStatus.ACTIVE)
        );
        CoupleRelationshipPolicy.ensureCanCreate(userId, existingForUser);

        List<RelationshipParticipant> participants = participantRepository.findByRelationshipId(relationship.id());
        if (participants.size() >= CoupleRelationshipPolicy.COUPLE_MAX_PARTICIPANTS) {
            throw new DomainException("COUPLE_FULL", "Couple already has two participants", HttpStatus.CONFLICT);
        }

        participantRepository.save(new RelationshipParticipant(
            UUID.randomUUID(),
            relationship.id(),
            userId,
            now
        ));

        List<RelationshipParticipant> updatedParticipants = participantRepository.findByRelationshipId(relationship.id());
        CoupleRelationshipPolicy.ensureExactlyTwoParticipantsWhenActive(updatedParticipants);

        Relationship active = relationshipRepository.save(new Relationship(
            relationship.id(),
            relationship.type(),
            RelationshipStatus.ACTIVE,
            relationship.createdAt(),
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
            InviteStatus.EXHAUSTED,
            invite.createdAt()
        ));

        return toView(active, updatedParticipants.stream().map(RelationshipParticipant::userId).toList());
    }

    @Transactional
    public void endCouple(UUID relationshipId, UUID userId) {
        Relationship relationship = coupleAuthorizationService.requireParticipantAccess(relationshipId, userId);
        var now = clockPort.now();

        relationshipRepository.save(new Relationship(
            relationship.id(),
            relationship.type(),
            RelationshipStatus.ENDED,
            relationship.createdAt(),
            now
        ));
    }

    private CoupleView toView(Relationship relationship, List<UUID> participantUserIds) {
        return new CoupleView(
            relationship.id(),
            relationship.status().name(),
            participantUserIds
        );
    }

    public record CoupleView(UUID id, String status, List<UUID> participantUserIds) {
    }

    public record InviteView(String token, java.time.OffsetDateTime expiresAt, String joinUrl) {
    }
}
