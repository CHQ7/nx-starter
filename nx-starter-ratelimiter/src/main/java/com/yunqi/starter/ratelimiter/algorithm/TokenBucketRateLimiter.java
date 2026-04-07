package com.yunqi.starter.ratelimiter.algorithm;

import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * 令牌桶限流算法（简化版）
 * <p>
 * 使用 Redisson 实现令牌桶限流
 *
 * @author nx
 */
@Slf4j
public class TokenBucketRateLimiter {

    private static final String TOKENS_FIELD = "tokens";
    private static final String LAST_TIME_FIELD = "last_time";

    /**
     * 尝试获取许可
     *
     * @param key       限流key
     * @param rate      令牌补充速率（每秒）
     * @param capacity  桶容量（最大突发量）
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int rate, int capacity) {
        return tryAcquire(key, rate, capacity, 1);
    }

    /**
     * 尝试获取许可
     *
     * @param key       限流key
     * @param rate      令牌补充速率（每秒）
     * @param capacity  桶容量（最大突发量）
     * @param permits   需要获取的令牌数
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int rate, int capacity, int permits) {
        String redisKey = "rate_limiter:token_bucket:" + key;

        try {
            long now = System.currentTimeMillis();

            // 获取当前状态
            Double tokensObj = RedisUtils.getInstance().hGet(redisKey, TOKENS_FIELD);
            Long lastTimeObj = RedisUtils.getInstance().hGet(redisKey, LAST_TIME_FIELD);

            double tokens = tokensObj != null ? tokensObj : capacity;
            long lastTime = lastTimeObj != null ? lastTimeObj : now;

            // 计算时间间隔，补充令牌
            long delta = Math.max(0, now - lastTime);
            double newTokens = Math.min(capacity, tokens + (delta * rate / 1000.0));

            // 判断是否有足够令牌
            if (newTokens < permits) {
                // 更新令牌数（不消耗）
                RedisUtils.getInstance().hSet(redisKey, TOKENS_FIELD, newTokens);
                RedisUtils.getInstance().hSet(redisKey, LAST_TIME_FIELD, now);
                // 设置过期时间
                RedisUtils.getInstance().expire(redisKey, (capacity / rate) + 60, TimeUnit.SECONDS);
                return false;
            }

            // 消耗令牌
            newTokens -= permits;
            RedisUtils.getInstance().hSet(redisKey, TOKENS_FIELD, newTokens);
            RedisUtils.getInstance().hSet(redisKey, LAST_TIME_FIELD, now);
            // 设置过期时间
            RedisUtils.getInstance().expire(redisKey, (capacity / rate) + 60, TimeUnit.SECONDS);

            return true;

        } catch (Exception e) {
            log.error("令牌桶限流异常: key={}, error={}", key, e.getMessage());
            // 异常时放行
            return true;
        }
    }

    /**
     * 获取许可（获取失败时抛出异常）
     *
     * @param key       限流key
     * @param rate      令牌补充速率（每秒）
     * @param capacity  桶容量
     * @param message   限流提示消息
     */
    public static void acquire(String key, int rate, int capacity, String message) {
        if (!tryAcquire(key, rate, capacity)) {
            throw new ServiceException(message);
        }
    }

    /**
     * 获取令牌桶当前状态
     *
     * @param key 限流key
     * @return 当前令牌数，获取失败返回 -1
     */
    public static double getTokens(String key) {
        try {
            String redisKey = "rate_limiter:token_bucket:" + key;
            Double tokens = RedisUtils.getInstance().hGet(redisKey, TOKENS_FIELD);
            return tokens != null ? tokens : -1;
        } catch (Exception e) {
            log.error("获取令牌桶状态异常: key={}, error={}", key, e.getMessage());
            return -1;
        }
    }

    /**
     * 重置令牌桶
     *
     * @param key      限流key
     * @param capacity 桶容量
     */
    public static void reset(String key, int capacity) {
        try {
            String redisKey = "rate_limiter:token_bucket:" + key;
            RedisUtils.getInstance().hSet(redisKey, TOKENS_FIELD, (double) capacity);
            RedisUtils.getInstance().hSet(redisKey, LAST_TIME_FIELD, System.currentTimeMillis());
        } catch (Exception e) {
            log.error("重置令牌桶异常: key={}, error={}", key, e.getMessage());
        }
    }
}
