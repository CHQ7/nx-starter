package com.yunqi.starter.ratelimiter.utils;

import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.ratelimiter.algorithm.SlidingWindowRateLimiter;
import com.yunqi.starter.ratelimiter.algorithm.TokenBucketRateLimiter;
import com.yunqi.starter.ratelimiter.enums.RateLimiterAlgorithm;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * 限流工具类
 * <p>
 * 提供编程式限流API，支持动态限流规则
 *
 * @author nx
 */
@Slf4j
public class RateLimiterUtils {

    private static final String RATE_LIMITER_CONFIG_KEY = "rate_limiter:config:";

    /**
     * 尝试获取许可（使用固定窗口）
     *
     * @param key   限流key
     * @param count 窗口内允许的最大请求数
     * @param time  窗口大小（秒）
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int count, int time) {
        return tryAcquire(key, count, time, RateLimiterAlgorithm.COUNTER);
    }

    /**
     * 尝试获取许可
     *
     * @param key       限流key
     * @param count     窗口内允许的最大请求数
     * @param time      窗口大小（秒）
     * @param algorithm 限流算法
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int count, int time, RateLimiterAlgorithm algorithm) {
        return tryAcquire(key, count, time, TimeUnit.SECONDS, algorithm);
    }

    /**
     * 尝试获取许可
     *
     * @param key       限流key
     * @param count     窗口内允许的最大请求数
     * @param time      窗口大小
     * @param timeUnit  时间单位
     * @param algorithm 限流算法
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int count, int time, TimeUnit timeUnit, RateLimiterAlgorithm algorithm) {
        // 先检查是否有动态配置
        int[] dynamicConfig = getDynamicLimit(key);
        if (dynamicConfig != null) {
            count = dynamicConfig[0];
            time = dynamicConfig[1];
        }

        return switch (algorithm) {
            case SLIDING_WINDOW -> SlidingWindowRateLimiter.tryAcquire(key, count, time, timeUnit);
            case TOKEN_BUCKET -> TokenBucketRateLimiter.tryAcquire(key, count, time);
            case COUNTER -> tryAcquireCounter(key, count, time, timeUnit);
        };
    }

    /**
     * 固定窗口计数器限流
     */
    private static boolean tryAcquireCounter(String key, int count, int time, TimeUnit timeUnit) {
        try {
            String redisKey = "rate_limiter:counter:" + key;
            Long currentCount = RedisUtils.getInstance().increment(redisKey);

            if (currentCount == 1) {
                // 第一次访问，设置过期时间
                RedisUtils.getInstance().expire(redisKey, time, timeUnit);
            }

            return currentCount <= count;
        } catch (Exception e) {
            log.error("固定窗口限流异常: key={}, error={}", key, e.getMessage());
            return true;
        }
    }

    /**
     * 获取许可（获取失败时抛出异常）
     *
     * @param key     限流key
     * @param count   窗口内允许的最大请求数
     * @param time    窗口大小（秒）
     * @param message 限流提示消息
     */
    public static void acquire(String key, int count, int time, String message) {
        if (!tryAcquire(key, count, time)) {
            throw new ServiceException(message);
        }
    }

    /**
     * 获取许可（获取失败时抛出异常）
     *
     * @param key       限流key
     * @param count     窗口内允许的最大请求数
     * @param time      窗口大小（秒）
     * @param algorithm 限流算法
     * @param message   限流提示消息
     */
    public static void acquire(String key, int count, int time, RateLimiterAlgorithm algorithm, String message) {
        if (!tryAcquire(key, count, time, algorithm)) {
            throw new ServiceException(message);
        }
    }

    /**
     * 设置动态限流规则
     *
     * @param key   限流key
     * @param count 窗口内允许的最大请求数
     * @param time  窗口大小（秒）
     */
    public static void setLimit(String key, int count, int time) {
        String configKey = RATE_LIMITER_CONFIG_KEY + key;
        RedisUtils.getInstance().set(configKey, count + ":" + time, 1, TimeUnit.HOURS);
        log.info("设置动态限流规则: key={}, count={}, time={}", key, count, time);
    }

    /**
     * 设置动态限流规则（带过期时间）
     *
     * @param key        限流key
     * @param count      窗口内允许的最大请求数
     * @param time       窗口大小（秒）
     * @param expireTime 过期时间
     * @param timeUnit   过期时间单位
     */
    public static void setLimit(String key, int count, int time, long expireTime, TimeUnit timeUnit) {
        String configKey = RATE_LIMITER_CONFIG_KEY + key;
        RedisUtils.getInstance().set(configKey, count + ":" + time, expireTime, timeUnit);
        log.info("设置动态限流规则: key={}, count={}, time={}, expire={} {}",
                key, count, time, expireTime, timeUnit);
    }

    /**
     * 清除动态限流规则
     *
     * @param key 限流key
     */
    public static void clearLimit(String key) {
        String configKey = RATE_LIMITER_CONFIG_KEY + key;
        RedisUtils.getInstance().delete(configKey);
        log.info("清除动态限流规则: key={}", key);
    }

    /**
     * 获取动态限流配置
     *
     * @param key 限流key
     * @return [count, time] 或 null
     */
    private static int[] getDynamicLimit(String key) {
        try {
            String configKey = RATE_LIMITER_CONFIG_KEY + key;
            String config = RedisUtils.getInstance().get(configKey);
            if (config == null || config.isEmpty()) {
                return null;
            }

            String[] parts = config.split(":");
            if (parts.length != 2) {
                return null;
            }

            return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
        } catch (Exception e) {
            log.warn("获取动态限流配置异常: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 获取当前限流计数
     *
     * @param key  限流key
     * @param time 窗口大小（秒）
     * @return 当前请求数
     */
    public static long getCurrentCount(String key, int time) {
        return SlidingWindowRateLimiter.getCurrentCount(key, time, TimeUnit.SECONDS);
    }

    /**
     * 重置限流计数器
     *
     * @param key 限流key
     */
    public static void reset(String key) {
        try {
            RedisUtils.getInstance().delete("rate_limiter:counter:" + key);
            RedisUtils.getInstance().delete("rate_limiter:sliding:" + key);
            RedisUtils.getInstance().delete("rate_limiter:token_bucket:" + key);
            log.info("重置限流计数器: key={}", key);
        } catch (Exception e) {
            log.error("重置限流计数器异常: key={}, error={}", key, e.getMessage());
        }
    }
}
