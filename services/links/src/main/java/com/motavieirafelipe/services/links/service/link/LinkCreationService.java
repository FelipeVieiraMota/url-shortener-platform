package com.motavieirafelipe.services.links.service.link;

import com.motavieirafelipe.services.links.domain.dto.request.CreateLinkRequest;
import com.motavieirafelipe.services.links.domain.dto.response.LinkResponse;
import com.motavieirafelipe.services.links.domain.entity.Link;
import com.motavieirafelipe.services.links.exception.InvalidLinkUrlException;
import com.motavieirafelipe.services.links.exception.ShortCodeGenerationException;
import com.motavieirafelipe.services.links.repository.ILinkRepository;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkCreation;
import com.motavieirafelipe.services.links.service.short_code.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkCreationService implements ILinkCreation {

    private static final int MAX_CODE_GENERATION_ATTEMPTS = 10;
    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

    private final ILinkRepository ILinkRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final Clock clock;

    @Transactional
    @Override
    public LinkResponse create(final UUID ownerId, final CreateLinkRequest request) {
        final URI originalUri = validateUrl(request.originalUrl());
        validateExpiration(request.expiresAt());

        final Link link = Link.builder()
                .shortCode(nextUniqueShortCode())
                .originalUrl(originalUri.toASCIIString())
                .ownerId(ownerId)
                .expiresAt(request.expiresAt())
                .build();

        return LinkResponse.from(ILinkRepository.save(link));
    }

    private void validateExpiration(final Instant expiresAt) {
        if (expiresAt != null && !expiresAt.isAfter(clock.instant())) {
            throw new IllegalArgumentException("Expiration must be in the future");
        }
    }

    private String nextUniqueShortCode() {
        for (int attempt = 0; attempt < MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            final String candidate = shortCodeGenerator.generate();
            if (!ILinkRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }
        throw new ShortCodeGenerationException();
    }

    private URI validateUrl(final String value) {
        try {
            final URI uri = URI.create(value.trim());
            final String scheme = uri.getScheme() == null
                    ? ""
                    : uri.getScheme().toLowerCase(Locale.ROOT);

            if (!ALLOWED_SCHEMES.contains(scheme) || uri.getHost() == null) {
                throw new InvalidLinkUrlException();
            }
            return uri.normalize();
        } catch (IllegalArgumentException exception) {
            throw new InvalidLinkUrlException();
        }
    }
}
