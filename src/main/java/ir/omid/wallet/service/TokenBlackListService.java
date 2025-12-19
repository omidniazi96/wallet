package ir.omid.wallet.service;

import java.time.Instant;

public interface TokenBlackListService {
    void blacklist(String jti, Instant expiresAt);

    boolean isBlackListed(String jti);
}
