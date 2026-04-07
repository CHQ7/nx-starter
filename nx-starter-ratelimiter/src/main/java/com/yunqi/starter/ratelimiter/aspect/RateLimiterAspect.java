package com.yunqi.starter.ratelimiter.aspect;

import cn.hutool.core.util.StrUtil;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.ratelimiter.algorithm.SlidingWindowRateLimiter;
import com.yunqi.starter.ratelimiter.algorithm.TokenBucketRateLimiter;
import com.yunqi.starter.ratelimiter.annotation.RateLimiter;
import com.yunqi.starter.ratelimiter.enums.LimitType;
import com.yunqi.starter.ratelimiter.enums.RateLimiterAlgorithm;
import com.yunqi.starter.redis.utils.RedisUtils;
import com.yunqi.starter.satoken.util.LoginHelper;
import com.yunqi.starter.web.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 限流切面
 *
 * @author nx
 */
@Slf4j
@Aspect
@AutoConfiguration
public class RateLimiterAspect {

    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    @Before("@annotation(rateLimiter)")
    public void doBefore(JoinPoint point, RateLimiter rateLimiter) {
        String key = buildKey(point, rateLimiter);
        int time = rateLimiter.time();
        int count = rateLimiter.count();
        RateLimiterAlgorithm algorithm = rateLimiter.algorithm();

        boolean acquired = switch (algorithm) {
            case SLIDING_WINDOW -> SlidingWindowRateLimiter.tryAcquire(key, count, time);
            case TOKEN_BUCKET -> TokenBucketRateLimiter.tryAcquire(key, count, time);
            case COUNTER -> tryAcquireCounter(key, count, time);
        };

        if (!acquired) {
            log.warn("限流触发，key={}，算法={}，限制={}/{}", key, algorithm, count, time);
            throw new ServiceException(rateLimiter.message());
        }
    }

    /**
     * 固定窗口计数器限流
     */
    private boolean tryAcquireCounter(String key, int count, int time) {
        try {
            String redisKey = "rate_limiter:counter:" + key;
            Long currentCount = RedisUtils.getInstance().increment(redisKey);

            if (currentCount == 1) {
                // 第一次访问，设置过期时间
                RedisUtils.getInstance().expire(redisKey, time, TimeUnit.SECONDS);
            }

            return currentCount <= count;
        } catch (Exception e) {
            log.error("固定窗口限流异常: key={}, error={}", key, e.getMessage());
            // 异常时放行
            return true;
        }
    }

    private String buildKey(JoinPoint point, RateLimiter rateLimiter) {
        StringBuilder key = new StringBuilder(rateLimiter.prefix());
        LimitType limitType = rateLimiter.limitType();

        switch (limitType) {
            case IP -> {
                HttpServletRequest request = ServletUtils.getRequest();
                key.append(ServletUtils.getClientIP(request));
            }
            case USER -> {
                Long userId = LoginHelper.getUserId();
                key.append(userId != null ? userId : "anonymous");
            }
            case CUSTOM -> {
                if (StrUtil.isNotBlank(rateLimiter.key())) {
                    String spelKey = parseSpel(point, rateLimiter.key());
                    key.append(spelKey);
                }
            }
            default -> {
                // 默认使用类名+方法名
                MethodSignature signature = (MethodSignature) point.getSignature();
                key.append(signature.getDeclaringTypeName()).append(":").append(signature.getName());
            }
        }

        return key.toString();
    }

    private String parseSpel(JoinPoint point, String spel) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Object[] args = point.getArgs();
        String[] paramNames = discoverer.getParameterNames(method);

        EvaluationContext context = new StandardEvaluationContext();
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }

        Expression expression = parser.parseExpression(spel);
        return expression.getValue(context, String.class);
    }
}
