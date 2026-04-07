package com.yunqi.starter.ratelimiter.algorithm;

import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * 滑动窗口限流算法（简化版）
 * <p>
 * 使用 Redisson RScoredSortedSet 实现滑动窗口计数
 *
 * @author nx
 */
@Slf4j
public class SlidingWindowRateLimiter {

    /**
     * 尝试获取许可
     *
     * @param key      限流key
     * @param count    窗口内允许的最大请求数
     * @param time     窗口大小（秒）
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int count, int time) {
        return tryAcquire(key, count, time, TimeUnit.SECONDS);
    }

    /**
     * 尝试获取许可
     *
     * @param key      限流key
     * @param count    窗口内允许的最大请求数
     * @param time     窗口大小
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, int count, int time, TimeUnit timeUnit) {
        long now = System.currentTimeMillis();
        long windowSize = timeUnit.toMillis(time);
        String redisKey = "rate_limiter:sliding:" + key;

        try {
            // 移除窗口外的旧记录
            removeOldEntries(redisKey, now - windowSize);

            // 获取当前窗口内的记录数
            int currentCount = RedisUtils.getInstance().zSize(redisKey);

            // 判断是否超过限制
            if (currentCount >= count) {
                return false;
            }

            // 添加当前请求记录
            String member = now + ":" + Thread.currentThread().getId() + ":" + java.util.UUID.randomUUID().toString().substring(0, 8);
            RedisUtils.getInstance().zAdd(redisKey, member, now);

            // 设置过期时间
            RedisUtils.getInstance().expire(redisKey, timeUnit.toSeconds(time) * 2, TimeUnit.SECONDS);

            return true;

        } catch (Exception e) {
            log.error("滑动窗口限流异常: key={}, error={}", key, e.getMessage());
            // 异常时放行
            return true;
        }
    }

    /**
     * 移除窗口外的旧记录
     */
    @SuppressWarnings("unchecked")
    private static void removeOldEntries(String key, long windowStart) {
        try {
            // 获取所有成员
            java.util.Collection<String> members = RedisUtils.getInstance().zRangeAll(key);
            if (members == null || members.isEmpty()) {
                return;
            }

            // 移除窗口外的记录
            for (String member : members) {
                Double score = RedisUtils.getInstance().zScore(key, member);
                if (score != null && score < windowStart) {
                    RedisUtils.getInstance().zRemove(key, member);
                }
            }
        } catch (Exception e) {
            log.warn("移除窗口外记录异常: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 获取许可（获取失败时抛出异常）
     *
     * @param key      限流key
     * @param count    窗口内允许的最大请求数
     * @param time     窗口大小（秒）
     * @param message  限流提示消息
     */
    public static void acquire(String key, int count, int time, String message) {
        if (!tryAcquire(key, count, time)) {
            throw new ServiceException(message);
        }
    }

    /**
     * 获取当前窗口内的请求数
     *
     * @param key      限流key
     * @param time     窗口大小
     * @param timeUnit 时间单位
     * @return 当前请求数
     */
    public static long getCurrentCount(String key, int time, TimeUnit timeUnit) {
        try {
            long windowStart = System.currentTimeMillis() - timeUnit.toMillis(time);
            String redisKey = "rate_limiter:sliding:" + key;

            // 移除窗口外的记录
            removeOldEntries(redisKey, windowStart);

            // 返回窗口内记录数
            return RedisUtils.getInstance().zSize(redisKey);

        } catch (Exception e) {
            log.error("获取滑动窗口计数异常: key={}, error={}", key, e.getMessage());
            return 0;
        }
    }
}
