package ir.omid.wallet.configs;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Value("${sso.client-id:wallet-backend}")
    private String clientId;

    @Nullable
    @Override
    public AbstractAuthenticationToken convert(Jwt source) {
        return new JwtAuthenticationToken(source, extractRoles(source));
    }

    private List<SimpleGrantedAuthority> extractRoles(Jwt jwt) {
        return Optional.ofNullable(jwt.getClaim("resource_access"))
                .map(i -> ((Map<?, ?>) i).get(clientId))
                .map(i -> ((Map<?, ?>) i).get("roles"))
                .filter(i -> i instanceof String)
                .map(i -> new SimpleGrantedAuthority("ROLE_".concat((String) i))).stream().toList();
    }
}
