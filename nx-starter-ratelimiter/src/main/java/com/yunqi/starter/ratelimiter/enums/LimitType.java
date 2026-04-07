package com.yunqi.starter.ratelimiter.enums;

/**
 * 限流类型枚举
 *
 * @author nx
 */
public enum LimitType {

    /**
     * 默认：全局限流
     */
    DEFAULT,

    /**
     * 根据IP限流
     */
    IP,

    /**
     * 根据用户限流（需登录）
     */
    USER,

    /**
     * 自定义key
     */
    CUSTOM
}
