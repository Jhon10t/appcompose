package com.monnet.payment.infrastructure.adapters.out.redis;

import com.monnet.payment.domain.ports.out.IdempotencyPort;
import java.time.Duration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RedisIdempotencyAdapter implements IdempotencyPort {

    private static final String KEY_PREFIX = "payment:idempotency:";
    private static final Duration LOCK_TTL = Duration.ofMinutes(10);

    private final ReactiveStringRedisTemplate redisTemplate;

    public RedisIdempotencyAdapter(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<Boolean> checkAndLock(String idempotencyKey) {
        String key = KEY_PREFIX + idempotencyKey;
        return redisTemplate.opsForValue()
                .setIfAbsent(key, "LOCKED", LOCK_TTL)
                .defaultIfEmpty(false);
    }
}
