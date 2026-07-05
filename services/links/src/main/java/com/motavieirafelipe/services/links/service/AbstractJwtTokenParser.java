package com.motavieirafelipe.services.links.service;

import com.motavieirafelipe.services.links.domain.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractJwtTokenParser {

    protected static final String EMAIL_CLAIM = "email";
    protected static final String ROLES_CLAIM = "roles";

    protected final JwtProperties properties;
    protected final Clock clock;
    protected final SecretKey key;

    public AbstractJwtTokenParser(final JwtProperties properties, final Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    public abstract Authentication parse(final String token);

    protected String asAuthority(final String role) {
        return role.startsWith("ROLE_") ? role : "ROLE_" + role;
    }

    protected Set<String> readRoles(final Claims claims) {
        final Collection<?> roles = claims.get(ROLES_CLAIM, Collection.class);
        if (roles == null) {
            return Set.of();
        }
        return roles.stream()
                .map(String::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}
