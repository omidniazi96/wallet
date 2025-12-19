package ir.omid.wallet.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class RedisTokenRevokeService implements TokenRevokeService {
    private static final String KEY_PREFIX = "revoked:jti:";
    private final StringRedisTemplate redisTemplate;

    public RedisTokenRevokeService(StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = stringRedisTemplate;
    }

    @Override
    public void revoke(String jti, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isZero() || ttl.isNegative()) return;
        redisTemplate.opsForValue().set(KEY_PREFIX.concat(jti), "1", ttl);
    }

    @Override
    public boolean isRevoked(String jti) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX.concat(jti)));
    }
}
