package com.motavieirafelipe.services.links.controller;

import com.motavieirafelipe.services.links.configuration.OpenApiConfiguration;
import com.motavieirafelipe.services.links.domain.dto.request.CreateLinkRequest;
import com.motavieirafelipe.services.links.domain.dto.response.LinkResponse;
import com.motavieirafelipe.services.links.domain.security.JwtPrincipal;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkCreation;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkDeactivation;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkFetch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/links")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class LinkController {

    private final ILinkCreation linkCreation;
    private final ILinkDeactivation linkDeactivation;
    private final ILinkFetch linkFetch;

    @PostMapping
    @Operation(summary = "Create a short link")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_AUTH)
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<@NonNull LinkResponse> create(
            @AuthenticationPrincipal final JwtPrincipal principal,
            @Valid @RequestBody final CreateLinkRequest request
    ) {
        final LinkResponse response = linkCreation.create(principal.userId(), request);
        return ResponseEntity
                .created(URI.create("/api/v1/links/" + response.id()))
                .body(response);
    }

    @GetMapping
    @Operation(summary = "List the current user's links")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_AUTH)
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<LinkResponse> list(@AuthenticationPrincipal final JwtPrincipal principal) {
        return linkFetch.fetchAllByOwnerIdOrderByCreatedAtDesc(principal.userId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one link owned by the current user")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_AUTH)
    public LinkResponse find(
            @AuthenticationPrincipal final JwtPrincipal principal,
            @PathVariable final UUID id
    ) {
        return linkFetch.fetchByIdAndOwnerId(principal.userId(), id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate one link owned by the current user")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_AUTH)
    public ResponseEntity<@NonNull Void> deactivate(
            @AuthenticationPrincipal final JwtPrincipal principal,
            @PathVariable final UUID id
    ) {
        linkDeactivation.deactivate(principal.userId(), id);
        return ResponseEntity.noContent().build();
    }
}
