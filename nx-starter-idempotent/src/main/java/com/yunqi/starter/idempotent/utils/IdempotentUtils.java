package com.yunqi.starter.idempotent.utils;

import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.idempotent.service.IdempotentTokenService;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 幂等性工具类
 * <p>
 * 提供编程式幂等控制，支持回调函数执行幂等操作
 *
 * @author nx
 */
@Slf4j
public class IdempotentUtils {

    /**
     * Redis Key前缀
     */
    private static final String IDEMPOTENT_KEY_PREFIX = "idempotent:lock:";

    /**
     * 默认过期时间（秒）
     */
    private static final int DEFAULT_EXPIRE_SECONDS = 60;

    /**
     * 执行幂等操作
     * <p>
     * 使用指定的key进行幂等控制，保证同一时间只有一个请求能执行
     *
     * @param key      幂等key
     * @param expire   过期时间
     * @param supplier 执行的回调函数
     * @param <T>      返回类型
     * @return 执行结果
     * @throws ServiceException 重复请求时抛出
     */
    public static <T> T execute(String key, Duration expire, Supplier<T> supplier) {
        String fullKey = IDEMPOTENT_KEY_PREFIX + key;

        // 尝试获取锁
        boolean locked = RedisUtils.setObjectIfAbsent(
                fullKey, "1", expire.getSeconds(), TimeUnit.SECONDS);

        if (!locked) {
            log.warn("幂等性校验失败，重复请求: {}", key);
            throw new ServiceException("请求处理中，请勿重复提交");
        }

        try {
            log.debug("幂等性校验通过，开始执行: {}", key);
            return supplier.get();
        } finally {
            // 执行完成后删除锁
            RedisUtils.getInstance().delete(fullKey);
            log.debug("幂等操作完成，释放锁: {}", key);
        }
    }

    /**
     * 执行幂等操作（默认60秒过期）
     *
     * @param key      幂等key
     * @param supplier 执行的回调函数
     * @param <T>      返回类型
     * @return 执行结果
     * @throws ServiceException 重复请求时抛出
     */
    public static <T> T execute(String key, Supplier<T> supplier) {
        return execute(key, Duration.ofSeconds(DEFAULT_EXPIRE_SECONDS), supplier);
    }

    /**
     * 执行幂等操作（无返回值）
     *
     * @param key      幂等key
     * @param expire   过期时间
     * @param runnable 执行的回调函数
     * @throws ServiceException 重复请求时抛出
     */
    public static void execute(String key, Duration expire, Runnable runnable) {
        execute(key, expire, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 执行幂等操作（无返回值，默认60秒过期）
     *
     * @param key      幂等key
     * @param runnable 执行的回调函数
     * @throws ServiceException 重复请求时抛出
     */
    public static void execute(String key, Runnable runnable) {
        execute(key, Duration.ofSeconds(DEFAULT_EXPIRE_SECONDS), runnable);
    }

    /**
     * 尝试执行幂等操作（不抛出异常）
     * <p>
     * 如果幂等校验失败，返回null，不抛出异常
     *
     * @param key      幂等key
     * @param expire   过期时间
     * @param supplier 执行的回调函数
     * @param <T>      返回类型
     * @return 执行结果，如果幂等校验失败返回null
     */
    public static <T> T tryExecute(String key, Duration expire, Supplier<T> supplier) {
        try {
            return execute(key, expire, supplier);
        } catch (ServiceException e) {
            log.debug("幂等性校验失败: {}", key);
            return null;
        }
    }

    /**
     * 尝试执行幂等操作（不抛出异常，默认60秒过期）
     *
     * @param key      幂等key
     * @param supplier 执行的回调函数
     * @param <T>      返回类型
     * @return 执行结果，如果幂等校验失败返回null
     */
    public static <T> T tryExecute(String key, Supplier<T> supplier) {
        return tryExecute(key, Duration.ofSeconds(DEFAULT_EXPIRE_SECONDS), supplier);
    }

    /**
     * 检查是否正在执行
     *
     * @param key 幂等key
     * @return 是否正在执行（true：已有请求在执行中）
     */
    public static boolean isExecuting(String key) {
        String fullKey = IDEMPOTENT_KEY_PREFIX + key;
        return RedisUtils.getInstance().hasKey(fullKey);
    }

    /**
     * 释放幂等锁
     *
     * @param key 幂等key
     */
    public static void release(String key) {
        String fullKey = IDEMPOTENT_KEY_PREFIX + key;
        RedisUtils.getInstance().delete(fullKey);
        log.debug("手动释放幂等锁: {}", key);
    }

    /**
     * 生成幂等key
     * <p>
     * 根据用户ID和业务标识生成唯一的幂等key
     *
     * @param userId 用户ID
     * @param bizKey 业务标识
     * @return 幂等key
     */
    public static String generateKey(Long userId, String bizKey) {
        return userId + ":" + bizKey;
    }

    /**
     * 生成幂等key
     * <p>
     * 根据多个参数生成唯一的幂等key
     *
     * @param params 参数列表
     * @return 幂等key
     */
    public static String generateKey(Object... params) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < params.length; i++) {
            if (i > 0) {
                sb.append(":");
            }
            sb.append(params[i]);
        }
        return sb.toString();
    }
}
