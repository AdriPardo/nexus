package com.nexus.content.api;

import com.nexus.content.application.ContentCatalogService;
import com.nexus.content.domain.ContentPack;
import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/packs")
public class ContentPackController {

    private final ContentCatalogService contentCatalogService;

    public ContentPackController(ContentCatalogService contentCatalogService) {
        this.contentCatalogService = contentCatalogService;
    }

    @GetMapping
    public List<PackResponse> listPacks(Authentication authentication) {
        return contentCatalogService.listPacks(currentUserId(authentication))
            .stream()
            .map(PackResponse::from)
            .toList();
    }

    @GetMapping("/{packId}")
    public PackResponse getPack(Authentication authentication, @PathVariable UUID packId) {
        return PackResponse.from(contentCatalogService.getPack(currentUserId(authentication), packId));
    }

    private UUID currentUserId(Authentication authentication) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return principal.userId();
    }

    public record PackResponse(
        UUID id,
        String slug,
        String name,
        String description,
        List<String> contextTypes,
        String contentRating,
        boolean premium,
        String status
    ) {
        static PackResponse from(ContentPack pack) {
            return new PackResponse(
                pack.id(),
                pack.slug(),
                pack.name(),
                pack.description(),
                pack.contextTypes().stream().map(Enum::name).toList(),
                pack.contentRating().name(),
                pack.premium(),
                pack.status().name()
            );
        }
    }
}
