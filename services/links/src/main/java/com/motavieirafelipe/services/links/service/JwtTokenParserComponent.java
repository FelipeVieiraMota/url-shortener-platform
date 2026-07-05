package com.motavieirafelipe.services.links.service;

import com.motavieirafelipe.services.links.domain.properties.JwtProperties;
import com.motavieirafelipe.services.links.domain.security.JwtPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class JwtTokenParserComponent extends AbstractJwtTokenParser {

    public JwtTokenParserComponent(JwtProperties properties, Clock clock) {
        super(properties, clock);
    }

    @Override
    public Authentication parse(final String token) {
        final Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .requireAudience(properties.audience())
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        final Set<String> roles = readRoles(claims);

        final JwtPrincipal principal = new JwtPrincipal(
            UUID.fromString(claims.getSubject()),
            claims.get(EMAIL_CLAIM, String.class),
            roles
        );

        final List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(this::asAuthority)
                .map(SimpleGrantedAuthority::new)
                .toList();

        return new UsernamePasswordAuthenticationToken(principal, null, authorities);
    }
}
