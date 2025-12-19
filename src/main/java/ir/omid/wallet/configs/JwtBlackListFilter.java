package ir.omid.wallet.configs;

import ir.omid.wallet.dto.events.RevokedTokenUsedEvent;
import ir.omid.wallet.service.EventPublisher;
import ir.omid.wallet.service.TokenRevokeService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtBlackListFilter extends OncePerRequestFilter {
    private final TokenRevokeService tokenRevokeService;
    private final RequestMatcher shouldApply;

    private final EventPublisher eventPublisher;

    @Value("${security.check.token.revocation.patterns:}")
    private List<String> supportedPatterns;

    public JwtBlackListFilter(TokenRevokeService tokenRevokeService, EventPublisher eventPublisher) {
        this.tokenRevokeService = tokenRevokeService;
        this.eventPublisher = eventPublisher;
        shouldApply = CollectionUtils.isEmpty(supportedPatterns) ? (request) -> false : new OrRequestMatcher(supportedPatterns.stream().map(p -> (RequestMatcher) PathPatternRequestMatcher.pathPattern(p)).toList());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String jti = jwtAuth.getToken().getId();
            if (jti != null && tokenRevokeService.isRevoked(jti)) {
                eventPublisher.publish(new RevokedTokenUsedEvent(jti));
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token revoked");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return shouldApply.matches(request);
    }
}
