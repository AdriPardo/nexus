package com.nexus.content.application;

import com.nexus.content.domain.Prompt;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromptRepository {

    Optional<Prompt> findActiveById(UUID promptId);

    List<Prompt> findActiveByPackIdOrdered(UUID packId);
}
