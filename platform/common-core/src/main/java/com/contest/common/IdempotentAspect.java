package com.contest.common;

import com.contest.common.annotation.Idempotent;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RedissonClient;
import org.redisson.api.RBucket;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {
    private final RedissonClient redissonClient;

    @Around("@annotation(com.contest.common.annotation.Idempotent)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        Method m = ((MethodSignature) pjp.getSignature()).getMethod();
        Idempotent ann = m.getAnnotation(Idempotent.class);
        String key = ann.key().isEmpty() ? m.getDeclaringClass().getSimpleName() + ":" + m.getName() : ann.key();
        String fullKey = "IDEMPOTENT:" + key + ":" + ContestContext.currentUserId();
        RBucket<Object> bucket = redissonClient.getBucket(fullKey);
        if (bucket.isExists()) return Result.fail(ErrorCode.CONFLICT, "duplicate request");
        Object res = pjp.proceed();
        bucket.set(res, ann.expire(), ann.unit());
        return res;
    }
}
