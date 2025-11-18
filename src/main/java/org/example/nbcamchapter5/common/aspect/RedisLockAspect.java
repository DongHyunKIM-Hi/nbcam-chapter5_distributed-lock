package org.example.nbcamchapter5.common.aspect;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.nbcamchapter5.common.annotation.RedisLock;
import org.example.nbcamchapter5.common.redis.service.RedisLockService;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisLockAspect {

    private final RedisLockService lockService;


    @Around("@annotation(redisLock)")
    public Object run(ProceedingJoinPoint joinPoint,
        RedisLock redisLock) throws Throwable {

        String keyPreFix = redisLock.key();
        String value = UUID.randomUUID().toString();

        Object[] args = joinPoint.getArgs();
        Object accountId = args[0];

        String key = keyPreFix + accountId;

        boolean locked = lockService.tryLock(key, value, redisLock.timeout());

        if (!locked) {
            log.info("락획득 실패 : {}", Thread.currentThread().getName());
            throw new IllegalStateException("이 계좌는 현재 처리 중입니다. 잠시 후 다시 시도해주세요.");
        }

        try {
            log.info("락획득 성공 : {}", Thread.currentThread().getName());
            return joinPoint.proceed();
        } finally {
            lockService.unlock(key, value);
        }
    }
}