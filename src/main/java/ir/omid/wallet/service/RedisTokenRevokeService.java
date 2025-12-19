package ir.omid.wallet.service;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RedisTokenRevokeService implements TokenRevokeService {

    @Override
    public void revoke(String jti, Instant expiresAt) {

    }

    @Override
    public boolean isRevoked(String jti) {
        return false;
    }
}
