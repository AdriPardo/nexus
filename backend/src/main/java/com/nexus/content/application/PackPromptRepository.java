package com.nexus.content.application;

import com.nexus.content.domain.PackPrompt;

import java.util.List;
import java.util.UUID;

public interface PackPromptRepository {

    List<PackPrompt> findByPackIdOrdered(UUID packId);
}
