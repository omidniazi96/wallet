package ir.omid.wallet.service;

import java.time.Instant;

public interface TokenRevokeService {
    void revoke(String jti, Instant expiresAt);

    boolean isRevoked(String jti);
}
