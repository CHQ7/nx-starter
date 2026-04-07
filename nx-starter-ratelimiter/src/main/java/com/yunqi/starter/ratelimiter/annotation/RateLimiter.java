package com.yunqi.starter.ratelimiter.annotation;

import com.yunqi.starter.ratelimiter.enums.LimitType;
import com.yunqi.starter.ratelimiter.enums.RateLimiterAlgorithm;

import java.lang.annotation.*;

/**
 * 限流注解
 *
 * @author nx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {

    /**
     * 限流key前缀
     */
    String prefix() default "rate_limiter:";

    /**
     * 限流key，支持SpEL表达式
     */
    String key() default "";

    /**
     * 限流时间窗口（秒）
     */
    int time() default 60;

    /**
     * 时间窗口内允许的最大请求数
     */
    int count() default 100;

    /**
     * 限流类型
     */
    LimitType limitType() default LimitType.DEFAULT;

    /**
     * 限流算法
     */
    RateLimiterAlgorithm algorithm() default RateLimiterAlgorithm.COUNTER;

    /**
     * 提示消息
     */
    String message() default "访问过于频繁，请稍后再试";
}
