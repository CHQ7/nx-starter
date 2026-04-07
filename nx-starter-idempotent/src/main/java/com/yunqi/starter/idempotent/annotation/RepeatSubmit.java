package com.yunqi.starter.idempotent.annotation;

import java.lang.annotation.*;

/**
 * 防重复提交注解
 *
 * @author nx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /**
     * 间隔时间（毫秒），小于此时间视为重复提交
     */
    int interval() default 5000;

    /**
     * 提示消息
     */
    String message() default "不允许重复提交，请稍后再试";

    /**
     * 自定义锁key（SpEL表达式）
     * <p>
     * 示例：
     * - #userId 使用参数名为userId的值
     * - #dto.orderNo 使用dto参数的orderNo属性
     * - #request.getHeader('X-Device-Id') 使用请求头
     * - T(cn.hutool.core.util.IdUtil).fastSimpleUUID() 调用静态方法
     * <p>
     * 如果为空，则使用默认策略：URI + IP + 参数MD5
     */
    String key() default "";

    /**
     * key前缀
     */
    String keyPrefix() default "repeat_submit:";

    /**
     * 是否使用分布式锁（Redisson）
     * <p>
     * true：使用Redisson分布式锁，支持锁续期
     * false：使用Redis SETNX，简单轻量
     */
    boolean useDistributedLock() default false;

    /**
     * 锁等待时间（秒），仅在使用分布式锁时有效
     */
    int waitTime() default 0;

    /**
     * 锁自动续期（看门狗），仅在使用分布式锁时有效
     * <p>
     * true：启用看门狗自动续期（默认30秒续期一次）
     * false：不自动续期
     */
    boolean watchDog() default false;
}
