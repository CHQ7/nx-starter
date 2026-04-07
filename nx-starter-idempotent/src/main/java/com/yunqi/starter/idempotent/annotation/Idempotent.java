package com.yunqi.starter.idempotent.annotation;

import java.lang.annotation.*;

/**
 * 幂等性注解
 * <p>
 * 用于防止重复提交，基于Token机制实现。
 * 使用方式：
 * 1. 前端先调用获取Token接口获取幂等Token
 * 2. 将Token放入请求头（Idempotency-Key）或参数中
 * 3. 方法执行前校验Token，消费后即删除，保证幂等性
 *
 * @author nx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * Token在请求头中的名称
     */
    String headerName() default "Idempotency-Key";

    /**
     * Token在请求参数中的名称
     */
    String paramName() default "idempotentKey";

    /**
     * Token过期时间（秒）
     * <p>
     * Token生成后在此时间内有效，过期后无法使用
     */
    int expireSeconds() default 300;

    /**
     * 提示消息
     */
    String message() default "重复请求，请稍后再试";

    /**
     * 是否从请求头中读取Token
     * <p>
     * true：优先从请求头读取，读取不到再从参数读取
     * false：只从参数读取
     */
    boolean fromHeader() default true;
}
