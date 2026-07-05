package com.motavieirafelipe.services.links.service.link.contracts;

import java.net.URI;

public interface ILinkResolution {
    URI resolve(final String shortCode);
}
