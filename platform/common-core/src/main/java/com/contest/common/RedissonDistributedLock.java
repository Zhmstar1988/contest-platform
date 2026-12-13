package com.contest.common;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonDistributedLock {
    private final RedissonClient redissonClient;

    public boolean tryLock(String key, long waitSec, long leaseSec) {
        RLock lock = redissonClient.getLock(key);
        try { return lock.tryLock(waitSec, leaseSec, TimeUnit.SECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
    }

    public void unlock(String key) {
        RLock lock = redissonClient.getLock(key);
        if (lock.isHeldByCurrentThread()) lock.unlock();
    }

    public <T> T execute(String key, long leaseSec, java.util.concurrent.Callable<T> cb) throws Exception {
        if (!tryLock(key, 3, leaseSec)) throw new BizException(ErrorCode.CONFLICT, "lock failed: " + key);
        try { return cb.call(); } finally { unlock(key); }
    }
}
