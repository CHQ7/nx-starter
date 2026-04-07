package com.yunqi.starter.ratelimiter.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 熔断器注解
 * <p>
 * 用于方法级别的熔断保护，当错误率或响应时间超过阈值时，自动熔断。
 *
 * @author nx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CircuitBreaker {

    /**
     * 熔断器名称（用于标识和统计）
     */
    String name() default "";

    /**
     * 失败率阈值（百分比，如 50 表示 50%）
     */
    int failureRateThreshold() default 50;

    /**
     * 慢调用率阈值（百分比）
     */
    int slowCallRateThreshold() default 80;

    /**
     * 慢调用时间阈值（毫秒）
     */
    int slowCallDurationThreshold() default 1000;

    /**
     * 熔断器开启持续时间
     */
    int waitDurationInOpenState() default 30;

    /**
     * 熔断器开启持续时间单位
     */
    TimeUnit waitDurationTimeUnit() default TimeUnit.SECONDS;

    /**
     * 半开状态允许的试探请求数
     */
    int permittedNumberOfCallsInHalfOpenState() default 5;

    /**
     * 统计时间窗口大小
     */
    int slidingWindowSize() default 60;

    /**
     * 统计时间窗口单位
     */
    TimeUnit slidingWindowTimeUnit() default TimeUnit.SECONDS;

    /**
     * 最小调用次数（低于此值不计算失败率）
     */
    int minimumNumberOfCalls() default 10;

    /**
     * 降级处理方法
     */
    String fallbackMethod() default "";

    /**
     * 熔断时的提示消息
     */
    String message() default "服务暂时不可用，请稍后再试";
}
