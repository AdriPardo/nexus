package com.nexus.content.application;

import com.nexus.content.domain.AgeContentPolicy;
import com.nexus.content.domain.ContentPack;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import com.nexus.user.application.UserRepository;
import com.nexus.user.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ContentCatalogService {

    private final ContentPackRepository contentPackRepository;
    private final UserRepository userRepository;
    private final ClockPort clockPort;

    public ContentCatalogService(ContentPackRepository contentPackRepository, UserRepository userRepository, ClockPort clockPort) {
        this.contentPackRepository = contentPackRepository;
        this.userRepository = userRepository;
        this.clockPort = clockPort;
    }

    @Transactional(readOnly = true)
    public List<ContentPack> listPacks(UUID userId) {
        User user = loadUser(userId);
        return contentPackRepository.findActivePacks()
            .stream()
            .filter(pack -> AgeContentPolicy.canAccess(pack.contentRating(), user.birthDate(), clockPort.now().toLocalDate()))
            .toList();
    }

    @Transactional(readOnly = true)
    public ContentPack getPack(UUID userId, UUID packId) {
        User user = loadUser(userId);
        ContentPack pack = contentPackRepository.findActivePackById(packId)
            .orElseThrow(() -> new DomainException("PACK_NOT_FOUND", "Pack was not found", HttpStatus.NOT_FOUND));

        if (!AgeContentPolicy.canAccess(pack.contentRating(), user.birthDate(), clockPort.now().toLocalDate())) {
            throw new DomainException("PACK_NOT_ALLOWED", "Pack is not available for this user", HttpStatus.FORBIDDEN);
        }

        return pack;
    }

    private User loadUser(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "User was not found", HttpStatus.NOT_FOUND));
    }
}
