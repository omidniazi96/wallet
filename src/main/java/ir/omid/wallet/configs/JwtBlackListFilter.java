package ir.omid.wallet.configs;

import ir.omid.wallet.service.TokenBlackListService;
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
    private final TokenBlackListService tokenBlackListService;
    private final RequestMatcher shouldApply;

    @Value("${security.check.token.revocation.patterns:}")
    private List<String> supportedPatterns;

    public JwtBlackListFilter(TokenBlackListService tokenBlackListService) {
        this.tokenBlackListService = tokenBlackListService;
        shouldApply = CollectionUtils.isEmpty(supportedPatterns) ? (request) -> false : new OrRequestMatcher(supportedPatterns.stream().map(p -> (RequestMatcher) PathPatternRequestMatcher.pathPattern(p)).toList());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String jti = jwtAuth.getToken().getId();
            if (jti != null && tokenBlackListService.isBlackListed(jti)) {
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
