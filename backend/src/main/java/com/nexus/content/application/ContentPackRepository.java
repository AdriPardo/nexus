package com.nexus.content.application;

import com.nexus.content.domain.ContentPack;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContentPackRepository {

    List<ContentPack> findActivePacks();

    Optional<ContentPack> findActivePackById(UUID packId);
}
