package com.yunqi.starter.ratelimiter.core;

import lombok.Getter;

/**
 * 熔断器状态
 *
 * @author nx
 */
@Getter
public enum CircuitBreakerState {

    /**
     * 关闭状态 - 正常处理请求
     */
    CLOSED("关闭", "正常处理请求"),

    /**
     * 开启状态 - 快速失败，拒绝请求
     */
    OPEN("开启", "熔断器开启，快速失败"),

    /**
     * 半开状态 - 允许试探性请求
     */
    HALF_OPEN("半开", "允许试探性请求");

    private final String label;
    private final String desc;

    CircuitBreakerState(String label, String desc) {
        this.label = label;
        this.desc = desc;
    }
}
