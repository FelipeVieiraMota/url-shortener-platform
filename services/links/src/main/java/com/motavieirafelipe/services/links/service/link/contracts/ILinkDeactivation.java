package com.motavieirafelipe.services.links.service.link.contracts;

import java.util.UUID;

public interface ILinkDeactivation {
    void deactivate(final UUID ownerId, final UUID linkId);
}
