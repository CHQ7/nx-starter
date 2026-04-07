package com.yunqi.starter.ratelimiter.aspect;

import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.ratelimiter.annotation.CircuitBreaker;
import com.yunqi.starter.ratelimiter.core.CircuitBreakerState;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.AutoConfiguration;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 熔断器切面
 * <p>
 * 实现基于错误率和响应时间的熔断保护
 *
 * @author nx
 */
@Slf4j
@Aspect
@AutoConfiguration
public class CircuitBreakerAspect {

    private static final String CIRCUIT_BREAKER_KEY_PREFIX = "circuit_breaker:";
    private static final String STATE_KEY = "state";
    private static final String FAILURE_COUNT_KEY = "failure_count";
    private static final String SUCCESS_COUNT_KEY = "success_count";
    private static final String LAST_OPEN_TIME_KEY = "last_open_time";

    @Around("@annotation(circuitBreaker)")
    public Object around(ProceedingJoinPoint point, CircuitBreaker circuitBreaker) throws Throwable {
        String name = getCircuitBreakerName(point, circuitBreaker);
        String key = CIRCUIT_BREAKER_KEY_PREFIX + name;

        // 获取当前状态
        CircuitBreakerState state = getCurrentState(key);

        // 根据状态处理
        switch (state) {
            case OPEN:
                // 检查是否可以切换到半开状态
                if (canTransitionToHalfOpen(key, circuitBreaker)) {
                    setState(key, CircuitBreakerState.HALF_OPEN);
                    return executeWithMetrics(point, key, circuitBreaker);
                }
                log.warn("熔断器已开启，快速失败: {}", name);
                return handleFallback(point, circuitBreaker);

            case HALF_OPEN:
                // 半开状态允许试探性请求
                return executeWithMetrics(point, key, circuitBreaker);

            case CLOSED:
            default:
                // 正常执行并统计
                return executeWithMetrics(point, key, circuitBreaker);
        }
    }

    /**
     * 执行并统计指标
     */
    private Object executeWithMetrics(ProceedingJoinPoint point, String key, CircuitBreaker circuitBreaker) throws Throwable {
        long startTime = System.currentTimeMillis();
        boolean success = false;

        try {
            Object result = point.proceed();
            success = true;
            return result;
        } catch (Throwable e) {
            // 业务异常也算失败
            success = false;
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            recordMetrics(key, success, duration, circuitBreaker);
        }
    }

    /**
     * 记录指标
     */
    private void recordMetrics(String key, boolean success, long duration, CircuitBreaker circuitBreaker) {
        try {
            String metricsKey = key + ":metrics:" + (System.currentTimeMillis() / 1000 / circuitBreaker.slidingWindowSize());

            if (success) {
                RedisUtils.getInstance().increment(metricsKey + ":success");
            } else {
                RedisUtils.getInstance().increment(metricsKey + ":failure");
            }

            // 记录慢调用
            if (duration > circuitBreaker.slowCallDurationThreshold()) {
                RedisUtils.getInstance().increment(metricsKey + ":slow");
            }

            // 设置过期时间
            RedisUtils.getInstance().expire(metricsKey, circuitBreaker.slidingWindowSize() * 2, TimeUnit.SECONDS);

            // 检查是否需要熔断
            checkAndTriggerCircuitBreaker(key, circuitBreaker);

        } catch (Exception e) {
            log.error("记录熔断器指标异常: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 检查并触发熔断
     */
    private void checkAndTriggerCircuitBreaker(String key, CircuitBreaker circuitBreaker) {
        try {
            // 计算窗口内的失败率和慢调用率
            long totalCalls = 0;
            long failureCalls = 0;
            long slowCalls = 0;

            long currentWindow = System.currentTimeMillis() / 1000 / circuitBreaker.slidingWindowSize();
            int windowCount = (int) (circuitBreaker.slidingWindowSize() / 10); // 采样最近几个窗口

            for (int i = 0; i < windowCount; i++) {
                String metricsKey = key + ":metrics:" + (currentWindow - i);

                String successStr = RedisUtils.getInstance().get(metricsKey + ":success");
                String failureStr = RedisUtils.getInstance().get(metricsKey + ":failure");
                String slowStr = RedisUtils.getInstance().get(metricsKey + ":slow");

                long success = successStr != null ? Long.parseLong(successStr) : 0;
                long failure = failureStr != null ? Long.parseLong(failureStr) : 0;
                long slow = slowStr != null ? Long.parseLong(slowStr) : 0;

                totalCalls += success + failure;
                failureCalls += failure;
                slowCalls += slow;
            }

            // 未达到最小调用次数，不触发熔断
            if (totalCalls < circuitBreaker.minimumNumberOfCalls()) {
                return;
            }

            // 计算失败率和慢调用率
            int failureRate = (int) ((failureCalls * 100) / totalCalls);
            int slowCallRate = (int) ((slowCalls * 100) / totalCalls);

            // 触发熔断条件
            if (failureRate >= circuitBreaker.failureRateThreshold() ||
                    slowCallRate >= circuitBreaker.slowCallRateThreshold()) {
                log.warn("熔断器触发: key={}, 失败率={}%, 慢调用率={}%", key, failureRate, slowCallRate);
                triggerCircuitBreaker(key, circuitBreaker);
            }

        } catch (Exception e) {
            log.error("检查熔断器状态异常: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 触发熔断
     */
    private void triggerCircuitBreaker(String key, CircuitBreaker circuitBreaker) {
        setState(key, CircuitBreakerState.OPEN);
        RedisUtils.getInstance().set(key + ":" + LAST_OPEN_TIME_KEY,
                System.currentTimeMillis(),
                circuitBreaker.waitDurationInOpenState() * 2,
                circuitBreaker.waitDurationTimeUnit());
    }

    /**
     * 是否可以切换到半开状态
     */
    private boolean canTransitionToHalfOpen(String key, CircuitBreaker circuitBreaker) {
        String lastOpenTimeStr = RedisUtils.getInstance().get(key + ":" + LAST_OPEN_TIME_KEY);
        if (lastOpenTimeStr == null) {
            return true;
        }

        long lastOpenTime = Long.parseLong(lastOpenTimeStr);
        long waitDuration = circuitBreaker.waitDurationTimeUnit().toMillis(circuitBreaker.waitDurationInOpenState());

        return System.currentTimeMillis() - lastOpenTime >= waitDuration;
    }

    /**
     * 获取当前状态
     */
    private CircuitBreakerState getCurrentState(String key) {
        String stateStr = RedisUtils.getInstance().get(key + ":" + STATE_KEY);
        if (stateStr == null) {
            return CircuitBreakerState.CLOSED;
        }
        try {
            return CircuitBreakerState.valueOf(stateStr);
        } catch (IllegalArgumentException e) {
            return CircuitBreakerState.CLOSED;
        }
    }

    /**
     * 设置状态
     */
    private void setState(String key, CircuitBreakerState state) {
        RedisUtils.getInstance().set(key + ":" + STATE_KEY, state.name(), 7, TimeUnit.DAYS);
    }

    /**
     * 获取熔断器名称
     */
    private String getCircuitBreakerName(ProceedingJoinPoint point, CircuitBreaker circuitBreaker) {
        if (!circuitBreaker.name().isEmpty()) {
            return circuitBreaker.name();
        }
        MethodSignature signature = (MethodSignature) point.getSignature();
        return signature.getDeclaringTypeName() + "." + signature.getName();
    }

    /**
     * 处理降级
     */
    private Object handleFallback(ProceedingJoinPoint point, CircuitBreaker circuitBreaker) {
        String fallbackMethod = circuitBreaker.fallbackMethod();
        if (!fallbackMethod.isEmpty()) {
            try {
                MethodSignature signature = (MethodSignature) point.getSignature();
                Object target = point.getTarget();
                Method method = target.getClass().getMethod(fallbackMethod, signature.getParameterTypes());
                return method.invoke(target, point.getArgs());
            } catch (Exception e) {
                log.error("执行降级方法异常: method={}, error={}", fallbackMethod, e.getMessage());
            }
        }
        throw new ServiceException(circuitBreaker.message());
    }
}
