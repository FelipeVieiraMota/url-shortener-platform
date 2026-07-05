package com.motavieirafelipe.services.links.service.link.contracts;

import com.motavieirafelipe.services.links.domain.dto.response.LinkResponse;
import com.motavieirafelipe.services.links.domain.dto.response.RedirectTarget;

import java.util.List;
import java.util.UUID;

public interface ILinkFetch {
    List<LinkResponse> fetchAllByOwnerIdOrderByCreatedAtDesc(final UUID ownerId);
    LinkResponse fetchByIdAndOwnerId(final UUID ownerId, final UUID linkId);
    RedirectTarget fetchByShortCode(final String shortCode);
}
