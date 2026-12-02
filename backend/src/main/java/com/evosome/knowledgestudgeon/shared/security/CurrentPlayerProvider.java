package com.evosome.knowledgestudgeon.shared.security;

import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Extracts the authenticated player from the access JWT (sub claim). */
@Component
public class CurrentPlayerProvider {

    public UUID requirePlayerId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            String subject = jwtAuth.getToken().getSubject();
            if (subject != null && !subject.isBlank()) {
                try {
                    return UUID.fromString(subject);
                } catch (IllegalArgumentException ignored) {
                    throw ApiException.invalidToken("Token subject is not a player id");
                }
            }
        }
        throw ApiException.invalidToken("Authentication required");
    }
}
