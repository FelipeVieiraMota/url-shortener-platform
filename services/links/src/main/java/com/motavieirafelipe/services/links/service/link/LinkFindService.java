package com.motavieirafelipe.services.links.service.link;

import com.motavieirafelipe.services.links.domain.dto.response.LinkResponse;
import com.motavieirafelipe.services.links.domain.dto.response.RedirectTarget;
import com.motavieirafelipe.services.links.domain.entity.Link;
import com.motavieirafelipe.services.links.exception.LinkNotFoundException;
import com.motavieirafelipe.services.links.repository.ILinkRepository;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkFetch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class LinkFindService implements ILinkFetch {

    private final ILinkRepository ILinkRepository;
    private final Clock clock;

    @Override
    public List<LinkResponse> fetchAllByOwnerIdOrderByCreatedAtDesc(final UUID ownerId) {
        return ILinkRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(LinkResponse::from)
                .toList();
    }

    @Override
    public LinkResponse fetchByIdAndOwnerId(final UUID ownerId, final UUID linkId) {
        return ILinkRepository.findByIdAndOwnerId(linkId, ownerId)
                .map(LinkResponse::from)
                .orElseThrow(LinkNotFoundException::new);
    }

    @Override
    @Cacheable(value = "popular-links", key = "#shortCode")
    public RedirectTarget fetchByShortCode(final String shortCode) {
        final Link link = ILinkRepository.findByShortCodeAndActiveTrue(shortCode)
                .filter(this::isNotExpired)
                .orElseThrow(LinkNotFoundException::new);

        return new RedirectTarget(link.getId(), link.getOriginalUrl());
    }

    private boolean isNotExpired(final Link link) {
        return link.getExpiresAt() == null || link.getExpiresAt().isAfter(clock.instant());
    }
}
