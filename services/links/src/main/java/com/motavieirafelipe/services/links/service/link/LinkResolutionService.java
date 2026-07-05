package com.motavieirafelipe.services.links.service.link;

import com.motavieirafelipe.services.links.domain.dto.response.RedirectTarget;
import com.motavieirafelipe.services.links.domain.events.ClickCountEventPublisher;
import com.motavieirafelipe.services.links.repository.ILinkRepository;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkFetch;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkResolution;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class LinkResolutionService implements ILinkResolution {

    private final ILinkRepository ILinkRepository;
    private final ClickCountEventPublisher clickCountEventPublisher;
    private final ILinkFetch linkFetch;

    public URI resolve(final String shortCode) {

        final RedirectTarget target = linkFetch.fetchByShortCode(shortCode);

        clickCountEventPublisher.publish(target.linkId());

        return URI.create(target.originalUrl());
    }
}
