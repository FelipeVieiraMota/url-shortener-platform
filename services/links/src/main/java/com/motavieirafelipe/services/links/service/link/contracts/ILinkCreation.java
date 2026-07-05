package com.motavieirafelipe.services.links.service.link.contracts;

import com.motavieirafelipe.services.links.domain.dto.request.CreateLinkRequest;
import com.motavieirafelipe.services.links.domain.dto.response.LinkResponse;

import java.util.UUID;

public interface ILinkCreation {
    LinkResponse create(final UUID ownerId, final CreateLinkRequest request);
}
