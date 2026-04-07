package com.yunqi.starter.redis.lock;

import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁模板
 *
 * 提供编程式分布式锁的便捷使用方式
 *
 * @author yunqi
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLockTemplate {

    private final RedisUtils redisUtils;

    /**
     * 执行带锁的操作
     *
     * @param lockKey     锁Key
     * @param waitTime    等待获取锁的时间（秒）
     * @param leaseTime   锁自动释放时间（秒），-1表示使用看门狗自动续期
     * @param supplier    业务逻辑
     * @param <T>         返回类型
     * @return 业务逻辑返回值，获取锁失败返回null
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, Supplier<T> supplier) {
        RLock lock = redisUtils.getLock(lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("Failed to acquire lock: {}", lockKey);
                return null;
            }
            log.debug("Lock acquired: {}", lockKey);
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while acquiring lock: {}", lockKey, e);
            return null;
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Lock released: {}", lockKey);
            }
        }
    }

    /**
     * 执行带锁的操作（使用看门狗自动续期）
     *
     * @param lockKey   锁Key
     * @param waitTime  等待获取锁的时间（秒）
     * @param supplier  业务逻辑
     * @param <T>       返回类型
     * @return 业务逻辑返回值，获取锁失败返回null
     */
    public <T> T executeWithLock(String lockKey, long waitTime, Supplier<T> supplier) {
        return executeWithLock(lockKey, waitTime, -1, supplier);
    }

    /**
     * 执行带锁的操作（无返回值）
     *
     * @param lockKey    锁Key
     * @param waitTime   等待获取锁的时间（秒）
     * @param leaseTime  锁自动释放时间（秒），-1表示使用看门狗自动续期
     * @param runnable   业务逻辑
     * @return 是否执行成功
     */
    public boolean executeWithLock(String lockKey, long waitTime, long leaseTime, Runnable runnable) {
        RLock lock = redisUtils.getLock(lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("Failed to acquire lock: {}", lockKey);
                return false;
            }
            log.debug("Lock acquired: {}", lockKey);
            runnable.run();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while acquiring lock: {}", lockKey, e);
            return false;
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Lock released: {}", lockKey);
            }
        }
    }

    /**
     * 执行带锁的操作（无返回值，使用看门狗）
     *
     * @param lockKey   锁Key
     * @param waitTime  等待获取锁的时间（秒）
     * @param runnable  业务逻辑
     * @return 是否执行成功
     */
    public boolean executeWithLock(String lockKey, long waitTime, Runnable runnable) {
        return executeWithLock(lockKey, waitTime, -1, runnable);
    }

    /**
     * 尝试获取锁并执行，失败时抛出异常
     *
     * @param lockKey     锁Key
     * @param waitTime    等待获取锁的时间（秒）
     * @param leaseTime   锁自动释放时间（秒）
     * @param supplier    业务逻辑
     * @param <T>         返回类型
     * @return 业务逻辑返回值
     * @throws LockAcquireException 获取锁失败时抛出
     */
    public <T> T executeWithLockOrThrow(String lockKey, long waitTime, long leaseTime, Supplier<T> supplier) {
        RLock lock = redisUtils.getLock(lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            if (!acquired) {
                throw new LockAcquireException("Failed to acquire lock: " + lockKey);
            }
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LockAcquireException("Interrupted while acquiring lock: " + lockKey, e);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 锁获取异常
     */
    public static class LockAcquireException extends RuntimeException {
        public LockAcquireException(String message) {
            super(message);
        }

        public LockAcquireException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
