package com.motavieirafelipe.services.links.service.link;

import com.motavieirafelipe.services.links.domain.entity.Link;
import com.motavieirafelipe.services.links.exception.LinkNotFoundException;
import com.motavieirafelipe.services.links.repository.ILinkRepository;
import com.motavieirafelipe.services.links.service.link.contracts.ILinkDeactivation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class LinkDeactivationService implements ILinkDeactivation {

    private final ILinkRepository ILinkRepository;
    private final CacheManager cacheManager;

    @Transactional
    public void deactivate(final UUID ownerId, final UUID linkId) {

        final Link link = ILinkRepository.findByIdAndOwnerId(linkId, ownerId)
                .orElseThrow(LinkNotFoundException::new);

        link.setActive(false);
        evictOneLinkCache(link.getShortCode());
    }

    @CacheEvict(value = "popular-links", key = "#shortCode")
    public void evictOneLinkCache(final String shortCode) {
        log.info("Deleting old cache for #shortCode Key : {} ", shortCode);
    }

    @Scheduled(fixedRateString = "${spring.cache.redis.time-to-live}")
    public void clearAllPopularLinksCache() {
        final Cache cache = cacheManager.getCache("popular-links");

        if (cache != null) {
            cache.clear();
            log.info("popular-links cache cleared");
        }
    }
}
