package com.yunqi.starter.ratelimiter.enums;

/**
 * 限流算法枚举
 *
 * @author nx
 */
public enum RateLimiterAlgorithm {

    /**
     * 固定窗口计数器
     * <p>
     * 最简单的限流算法，将时间划分为固定窗口，每个窗口内计数。
     * 缺点：窗口边界可能出现双倍流量。
     */
    COUNTER,

    /**
     * 滑动窗口
     * <p>
     * 使用 Redis ZSet 记录每个请求的时间戳，只统计窗口内的请求。
     * 优点：比固定窗口更精准，避免窗口边界突发。
     * 缺点：Redis 操作较多，性能略低。
     */
    SLIDING_WINDOW,

    /**
     * 令牌桶
     * <p>
     * 以恒定速率补充令牌，请求消耗令牌。允许一定程度的突发流量。
     * 优点：平滑限流，支持突发流量。
     * 缺点：实现较复杂，需要维护状态。
     */
    TOKEN_BUCKET
}
