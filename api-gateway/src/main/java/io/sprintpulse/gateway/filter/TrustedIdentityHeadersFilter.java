package io.sprintpulse.gateway.filter;

import java.util.stream.Collectors;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Removes identity headers supplied by callers. Re-adds them only when the
 * reactive security context contains a successfully validated JWT.
 */
@Component
public class TrustedIdentityHeadersFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        ServerWebExchange sanitized = exchange.mutate()
                .request(request -> request.headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Email");
                    headers.remove("X-User-Roles");
                })).build();

        return sanitized.getPrincipal()
                .cast(Authentication.class)
                .filter(Authentication::isAuthenticated)
                .ofType(JwtAuthenticationToken.class)
                .map(auth -> {
                    var jwt = auth.getToken();
                    String subject = jwt.getSubject();
                    String email = jwt.getClaimAsString("email");
                    String roles = auth.getAuthorities().stream()
                            .map(a -> a.getAuthority().replaceFirst("^ROLE_", ""))
                            .collect(Collectors.joining(","));
                    return sanitized.mutate().request(request -> request.headers(headers -> {
                        if (subject != null) headers.set("X-User-Id", subject);
                        if (email != null) headers.set("X-User-Email", email);
                        if (!roles.isBlank()) headers.set("X-User-Roles", roles);
                    })).build();
                })
                .defaultIfEmpty(sanitized)
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}
