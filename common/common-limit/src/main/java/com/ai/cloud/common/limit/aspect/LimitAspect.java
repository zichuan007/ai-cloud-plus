package com.ai.cloud.common.limit.aspect;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ai.cloud.common.limit.annotation.Idempotent;
import com.ai.cloud.common.limit.annotation.RateLimit;
import com.ai.cloud.common.limit.rate.RedisRateLimiter;

/**
 * 限流切面
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Aspect
public class LimitAspect {

    private final RedisRateLimiter rateLimiter;
    private final RedisTemplate<String, Object> redisTemplate;

    public LimitAspect(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.rateLimiter = new RedisRateLimiter(redisTemplate);
    }

    @Around("@annotation(com.ai.cloud.common.limit.annotation.RateLimit)")
    public Object aroundRateLimit(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        String key = buildKey(rateLimit.key(), method.getName());
        Duration window = Duration.of(rateLimit.period(), rateLimit.timeUnit().toChronoUnit());

        if (!rateLimiter.tryAcquire(key, rateLimit.limit(), window)) {
            throw new RuntimeException(rateLimit.message());
        }

        return point.proceed();
    }

    @Around("@annotation(com.ai.cloud.common.limit.annotation.Idempotent)")
    public Object aroundIdempotent(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Idempotent idempotent = method.getAnnotation(Idempotent.class);

        String key = buildIdempotentKey(idempotent.key(), method.getName());
        Duration expire = Duration.of(idempotent.expire(), idempotent.timeUnit().toChronoUnit());

        Boolean success =
                redisTemplate.opsForValue().setIfAbsent(key, UUID.randomUUID().toString(), expire);

        if (!Boolean.TRUE.equals(success)) {
            throw new RuntimeException(idempotent.message());
        }

        return point.proceed();
    }

    private String buildKey(String prefix, String methodName) {
        String clientId = getClientId();
        return "rate_limit:" + (prefix.isEmpty() ? methodName : prefix) + ":" + clientId;
    }

    private String buildIdempotentKey(String prefix, String methodName) {
        String clientId = getClientId();
        return "idempotent:" + (prefix.isEmpty() ? methodName : prefix) + ":" + clientId;
    }

    private String getClientId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            String xForwardedFor = attributes.getRequest().getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return attributes.getRequest().getRemoteAddr();
        }
        return "unknown";
    }
}
