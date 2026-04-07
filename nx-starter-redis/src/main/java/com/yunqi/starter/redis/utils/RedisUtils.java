package com.yunqi.starter.redis.utils;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.*;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Redis 工具类
 *
 * 基于 Redisson 封装常用 Redis 操作
 *
 * @author yunqi
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtils {

    private final RedissonClient redissonClient;

    // ==================== 通用操作 ====================

    /**
     * 删除 key
     */
    public boolean delete(String key) {
        return redissonClient.getBucket(key).delete();
    }

    /**
     * 批量删除 key
     */
    public long delete(Collection<String> keys) {
        return redissonClient.getKeys().delete(keys.toArray(new String[0]));
    }

    /**
     * 判断 key 是否存在
     */
    public boolean hasKey(String key) {
        return redissonClient.getBucket(key).isExists();
    }

    /**
     * 设置过期时间
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        return redissonClient.getBucket(key).expire(Duration.ofMillis(unit.toMillis(timeout)));
    }

    /**
     * 设置过期时间（秒）
     */
    public boolean expire(String key, long seconds) {
        return expire(key, seconds, TimeUnit.SECONDS);
    }

    /**
     * 获取过期时间（秒）
     */
    public long getExpireTime(String key) {
        Long remainTimeToLive = redissonClient.getBucket(key).remainTimeToLive();
        return remainTimeToLive != null ? remainTimeToLive / 1000 : -1;
    }

    /**
     * 清除过期时间
     */
    public boolean persist(String key) {
        return redissonClient.getBucket(key).clearExpire();
    }

    /**
     * 模糊匹配 keys
     */
    public Iterable<String> keys(String pattern) {
        return redissonClient.getKeys().getKeysByPattern(pattern);
    }

    // ==================== String 操作 ====================

    /**
     * 设置字符串值
     */
    public <T> void set(String key, T value) {
        redissonClient.getBucket(key).set(value);
    }

    /**
     * 设置字符串值，带过期时间
     */
    public <T> void set(String key, T value, long timeout, TimeUnit unit) {
        redissonClient.getBucket(key).set(value, Duration.ofMillis(unit.toMillis(timeout)));
    }

    /**
     * 设置字符串值，带过期时间（秒）
     */
    public <T> void set(String key, T value, long seconds) {
        set(key, value, seconds, TimeUnit.SECONDS);
    }

    /**
     * 仅在 key 不存在时设置值
     */
    public <T> boolean setIfAbsent(String key, T value) {
        return redissonClient.getBucket(key).setIfAbsent(value);
    }

    /**
     * 仅在 key 不存在时设置值，带过期时间
     */
    public <T> boolean setIfAbsent(String key, T value, long timeout, TimeUnit unit) {
        return redissonClient.getBucket(key).setIfAbsent(value, Duration.ofMillis(unit.toMillis(timeout)));
    }

    /**
     * 获取字符串值
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) redissonClient.getBucket(key).get();
    }

    /**
     * 获取并删除
     */
    @SuppressWarnings("unchecked")
    public <T> T getAndDelete(String key) {
        return (T) redissonClient.getBucket(key).getAndDelete();
    }

    /**
     * 获取并设置新值
     */
    @SuppressWarnings("unchecked")
    public <T> T getAndSet(String key, T value) {
        return (T) redissonClient.getBucket(key).getAndSet(value);
    }

    // ==================== Hash 操作 ====================

    /**
     * 设置 Hash 字段值
     */
    public <T> void hSet(String key, String field, T value) {
        redissonClient.getMap(key).put(field, value);
    }

    /**
     * 批量设置 Hash 字段值
     */
    public void hPutAll(String key, Map<String, Object> map) {
        redissonClient.<String, Object>getMap(key).putAll(map);
    }

    /**
     * 获取 Hash 字段值
     */
    @SuppressWarnings("unchecked")
    public <T> T hGet(String key, String field) {
        return (T) redissonClient.<String, Object>getMap(key).get(field);
    }

    /**
     * 获取整个 Hash
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> hGetAll(String key) {
        return (Map<String, Object>) redissonClient.<String, Object>getMap(key).readAllMap();
    }

    /**
     * 删除 Hash 字段
     */
    public long hDelete(String key, Object... fields) {
        return redissonClient.getMap(key).fastRemove(fields);
    }

    /**
     * 判断 Hash 字段是否存在
     */
    public boolean hHasKey(String key, String field) {
        return redissonClient.getMap(key).containsKey(field);
    }

    /**
     * Hash 字段自增
     */
    public long hIncrement(String key, String field, long delta) {
        RMap<String, Long> map = redissonClient.getMap(key);
        return map.addAndGet(field, delta);
    }

    /**
     * Hash 字段自增（double）
     */
    public double hIncrement(String key, String field, double delta) {
        RMap<String, Double> map = redissonClient.getMap(key);
        return map.addAndGet(field, delta);
    }

    // ==================== List 操作 ====================

    /**
     * 从左侧推入列表
     */
    public <T> void lPush(String key, T value) {
        redissonClient.<T>getDeque(key).addFirst(value);
    }

    /**
     * 从右侧推入列表
     */
    public <T> void rPush(String key, T value) {
        redissonClient.<T>getDeque(key).addLast(value);
    }

    /**
     * 从左侧弹出
     */
    @SuppressWarnings("unchecked")
    public <T> T lPop(String key) {
        return (T) redissonClient.getDeque(key).pollFirst();
    }

    /**
     * 从右侧弹出
     */
    @SuppressWarnings("unchecked")
    public <T> T rPop(String key) {
        return (T) redissonClient.getDeque(key).pollLast();
    }

    /**
     * 获取列表指定位置元素
     */
    @SuppressWarnings("unchecked")
    public <T> T lIndex(String key, int index) {
        return (T) redissonClient.getList(key).get(index);
    }

    /**
     * 获取列表长度
     */
    public int lSize(String key) {
        return redissonClient.getList(key).size();
    }

    /**
     * 获取列表所有元素
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> lRange(String key) {
        return (List<T>) redissonClient.getList(key).readAll();
    }

    /**
     * 获取列表指定范围元素
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> lRange(String key, int fromIndex, int toIndex) {
        return (List<T>) redissonClient.getList(key).subList(fromIndex, toIndex);
    }

    // ==================== Set 操作 ====================

    /**
     * 添加 Set 元素
     */
    @SafeVarargs
    public final <T> boolean sAdd(String key, T... members) {
        RSet<T> set = redissonClient.getSet(key);
        return set.addAll(List.of(members));
    }

    /**
     * 添加 Set 元素
     */
    public <T> boolean sAdd(String key, Collection<T> members) {
        RSet<T> set = redissonClient.getSet(key);
        return set.addAll(members);
    }

    /**
     * 获取 Set 所有元素
     */
    @SuppressWarnings("unchecked")
    public <T> Set<T> sMembers(String key) {
        return (Set<T>) redissonClient.getSet(key).readAll();
    }

    /**
     * 判断 Set 是否包含元素
     */
    public <T> boolean sIsMember(String key, T member) {
        RSet<T> set = redissonClient.getSet(key);
        return set.contains(member);
    }

    /**
     * 删除 Set 元素
     */
    @SafeVarargs
    public final <T> boolean sRemove(String key, T... members) {
        RSet<T> set = redissonClient.getSet(key);
        return set.removeAll(Set.of(members));
    }

    /**
     * 获取 Set 大小
     */
    public int sSize(String key) {
        return redissonClient.getSet(key).size();
    }

    // ==================== Sorted Set 操作 ====================

    /**
     * 添加 ZSet 元素
     */
    public <T> boolean zAdd(String key, T member, double score) {
        RScoredSortedSet<T> sortedSet = redissonClient.getScoredSortedSet(key);
        return sortedSet.add(score, member);
    }

    /**
     * 获取 ZSet 指定范围元素（按分数升序）
     */
    @SuppressWarnings("unchecked")
    public <T> Collection<T> zRange(String key, int start, int end) {
        RScoredSortedSet<T> sortedSet = redissonClient.getScoredSortedSet(key);
        return sortedSet.valueRange(start, end);
    }

    /**
     * 获取 ZSet 所有元素（按分数升序）
     */
    @SuppressWarnings("unchecked")
    public <T> Collection<T> zRangeAll(String key) {
        RScoredSortedSet<T> sortedSet = redissonClient.getScoredSortedSet(key);
        return sortedSet.readAll();
    }

    /**
     * 获取 ZSet 元素分数
     */
    public <T> Double zScore(String key, T member) {
        RScoredSortedSet<T> sortedSet = redissonClient.getScoredSortedSet(key);
        return sortedSet.getScore(member);
    }

    /**
     * 删除 ZSet 元素
     */
    public <T> boolean zRemove(String key, T member) {
        RScoredSortedSet<T> sortedSet = redissonClient.getScoredSortedSet(key);
        return sortedSet.remove(member);
    }

    /**
     * 获取 ZSet 大小
     */
    public int zSize(String key) {
        return redissonClient.getScoredSortedSet(key).size();
    }

    // ==================== 原子操作 ====================

    /**
     * 自增
     */
    public long increment(String key) {
        return redissonClient.getAtomicLong(key).incrementAndGet();
    }

    /**
     * 自增（指定步长）
     */
    public long increment(String key, long delta) {
        return redissonClient.getAtomicLong(key).addAndGet(delta);
    }

    /**
     * 自减
     */
    public long decrement(String key) {
        return redissonClient.getAtomicLong(key).decrementAndGet();
    }

    // ==================== 分布式锁 ====================

    /**
     * 获取分布式锁
     */
    public RLock getLock(String key) {
        return redissonClient.getLock(key);
    }

    /**
     * 尝试获取锁（非阻塞）
     *
     * @param key       锁key
     * @param waitTime  等待时间
     * @param leaseTime 自动释放时间（-1 表示使用看门狗自动续期）
     * @param unit      时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit unit) {
        try {
            RLock lock = redissonClient.getLock(key);
            return lock.tryLock(waitTime, leaseTime, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Failed to acquire lock: {}", key, e);
            return false;
        }
    }

    /**
     * 尝试获取锁（默认使用看门狗自动续期）
     */
    public boolean tryLock(String key, long waitTime, TimeUnit unit) {
        return tryLock(key, waitTime, -1, unit);
    }

    /**
     * 释放锁
     */
    public void unlock(String key) {
        RLock lock = redissonClient.getLock(key);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 检查锁是否被当前线程持有
     */
    public boolean isLocked(String key) {
        return redissonClient.getLock(key).isHeldByCurrentThread();
    }

    // ==================== 限流器 ====================

    /**
     * 获取限流器
     */
    public RRateLimiter getRateLimiter(String key) {
        return redissonClient.getRateLimiter(key);
    }

    // ==================== 布隆过滤器 ====================

    /**
     * 获取布隆过滤器
     */
    public <T> RBloomFilter<T> getBloomFilter(String key) {
        return redissonClient.getBloomFilter(key);
    }

    /**
     * 初始化布隆过滤器
     *
     * @param key             过滤器key
     * @param expectedInsertions 预期插入数量
     * @param falseProbability   误判率
     */
    public <T> void initBloomFilter(String key, long expectedInsertions, double falseProbability) {
        RBloomFilter<T> bloomFilter = redissonClient.getBloomFilter(key);
        bloomFilter.tryInit(expectedInsertions, falseProbability);
    }

    // ==================== 静态方法（供非Spring管理类使用） ====================

    private static RedisUtils instance;

    @PostConstruct
    public void init() {
        instance = this;
    }

    public static RedisUtils getInstance() {
        return instance;
    }

    /**
     * 设置对象（仅在key不存在时）
     */
    public static boolean setObjectIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        return getInstance().setIfAbsent(key, value, timeout, unit);
    }


    /**
     * 执行 Pipeline 批量操作
     */
    public void pipeline(Consumer<RedissonClient> consumer) {
        RBatch batch = redissonClient.createBatch();
        consumer.accept(redissonClient);
    }

    // ==================== 延迟队列 ====================

    /**
     * 添加延迟队列元素
     */
    public <T> void addDelayedQueue(String key, T item, long delay, TimeUnit unit) {
        RDelayedQueue<T> delayedQueue = redissonClient.getDelayedQueue(redissonClient.<T>getQueue(key));
        delayedQueue.offer(item, delay, unit);
    }
}
