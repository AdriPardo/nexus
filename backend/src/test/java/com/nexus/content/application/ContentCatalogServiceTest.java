package com.nexus.content.application;

import com.nexus.content.domain.ContentPack;
import com.nexus.content.domain.ContentRating;
import com.nexus.content.domain.ContextType;
import com.nexus.content.domain.PackStatus;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import com.nexus.user.application.UserRepository;
import com.nexus.user.domain.User;
import com.nexus.user.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContentCatalogServiceTest {

    private ContentPackRepository contentPackRepository;
    private UserRepository userRepository;
    private ContentCatalogService service;

    @BeforeEach
    void setUp() {
        contentPackRepository = mock(ContentPackRepository.class);
        userRepository = mock(UserRepository.class);
        ClockPort clockPort = () -> OffsetDateTime.parse("2026-08-12T10:00:00Z");
        service = new ContentCatalogService(contentPackRepository, userRepository, clockPort);
    }

    @Test
    void filtersOutAdultPacksForMinorUsers() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user(userId, LocalDate.of(2012, 1, 1))));
        when(contentPackRepository.findActivePacks()).thenReturn(List.of(
            pack("general", ContentRating.GENERAL),
            pack("adult", ContentRating.ADULT)
        ));

        List<ContentPack> packs = service.listPacks(userId);

        assertThat(packs).extracting(ContentPack::slug).containsExactly("general");
    }

    @Test
    void blocksDirectAccessToAdultPackForMinorUsers() {
        UUID userId = UUID.randomUUID();
        UUID packId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user(userId, LocalDate.of(2012, 1, 1))));
        when(contentPackRepository.findActivePackById(packId)).thenReturn(Optional.of(pack(packId, "adult", ContentRating.ADULT)));

        assertThatThrownBy(() -> service.getPack(userId, packId))
            .isInstanceOf(DomainException.class)
            .hasMessage("Pack is not available for this user");
    }

    private User user(UUID userId, LocalDate birthDate) {
        return new User(
            userId,
            "alex@example.com",
            "alex",
            "Alex",
            null,
            birthDate,
            "ES",
            "Europe/Madrid",
            UserStatus.ACTIVE,
            OffsetDateTime.parse("2026-08-01T10:00:00Z"),
            OffsetDateTime.parse("2026-08-10T10:00:00Z"),
            OffsetDateTime.parse("2026-08-10T10:00:00Z")
        );
    }

    private ContentPack pack(String slug, ContentRating rating) {
        return pack(UUID.randomUUID(), slug, rating);
    }

    private ContentPack pack(UUID id, String slug, ContentRating rating) {
        return new ContentPack(
            id,
            slug,
            slug,
            slug + " description",
            List.of(ContextType.COUPLE),
            rating,
            false,
            null,
            PackStatus.ACTIVE,
            OffsetDateTime.parse("2026-08-01T10:00:00Z")
        );
    }
}
