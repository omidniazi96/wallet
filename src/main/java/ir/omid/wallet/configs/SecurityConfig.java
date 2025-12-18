package ir.omid.wallet.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Configuration
public class SecurityConfig {

    @Value("${sso.client-id:wallet-backend}")
    private String clientId;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(j -> new JwtAuthenticationToken(j, extractRoles(j)))))
                .build();
    }

    private List<SimpleGrantedAuthority> extractRoles(Jwt jwt) {
        return Optional.ofNullable(jwt.getClaim("resource_access"))
                .map(i -> ((Map<?, ?>) i).get(clientId))
                .map(i -> ((Map<?, ?>) i).get("roles"))
                .filter(i -> i instanceof String)
                .map(i -> new SimpleGrantedAuthority("ROLE_".concat((String) i))).stream().toList();
    }
}