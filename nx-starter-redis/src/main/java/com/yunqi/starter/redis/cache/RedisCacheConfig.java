package com.yunqi.starter.redis.cache;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.redisson.spring.data.connection.RedissonConnectionFactory;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

/**
 * Redis Cache 配置类
 *
 * 配置 Spring Cache 使用 Redis 作为缓存存储
 *
 * @author yunqi
 */
@Configuration
@EnableCaching
public class RedisCacheConfig implements CachingConfigurer {

    /**
     * 默认缓存过期时间：30分钟
     */
    public static final Duration DEFAULT_TTL = Duration.ofMinutes(30);

    /**
     * 缓存配置前缀
     */
    public static final String CACHE_PREFIX = "nx:cache:";

    /**
     * 配置 CacheManager
     */
    @Bean
    public CacheManager cacheManager(RedissonConnectionFactory connectionFactory) {
        // 配置 Jackson 序列化
        Jackson2JsonRedisSerializer<Object> serializer = createJacksonSerializer();

        // 基础缓存配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(DEFAULT_TTL)
                .prefixCacheNameWith(CACHE_PREFIX)
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new org.springframework.data.redis.serializer.StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
                .disableCachingNullValues();

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withCacheConfiguration("user", getCacheConfig(Duration.ofHours(1)))      // 用户缓存：1小时
                .withCacheConfiguration("auth", getCacheConfig(Duration.ofMinutes(10)))  // 认证缓存：10分钟
                .withCacheConfiguration("dict", getCacheConfig(Duration.ofDays(1)))      // 字典缓存：1天
                .withCacheConfiguration("config", getCacheConfig(Duration.ofHours(2)))   // 配置缓存：2小时
                .transactionAware()
                .build();
    }

    /**
     * 自定义缓存 Key 生成器
     * 格式：类名:方法名:参数值
     */
    @Bean("cacheKeyGenerator")
    public KeyGenerator keyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(target.getClass().getSimpleName()).append(":");
            sb.append(method.getName()).append(":");
            if (params.length > 0) {
                for (Object param : params) {
                    if (param != null) {
                        sb.append(param.toString()).append("-");
                    } else {
                        sb.append("null-");
                    }
                }
                sb.deleteCharAt(sb.length() - 1); // 删除最后一个 "-"
            }
            return sb.toString();
        };
    }

    /**
     * 创建指定过期时间的缓存配置
     */
    private RedisCacheConfiguration getCacheConfig(Duration ttl) {
        Jackson2JsonRedisSerializer<Object> serializer = createJacksonSerializer();

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .prefixCacheNameWith(CACHE_PREFIX)
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new org.springframework.data.redis.serializer.StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
                .disableCachingNullValues();
    }

    /**
     * 创建 Jackson 序列化器
     */
    private Jackson2JsonRedisSerializer<Object> createJacksonSerializer() {
        ObjectMapper mapper = new ObjectMapper();
        // 激活默认类型信息，支持多态反序列化
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        // 支持 JDK 8 日期时间
        mapper.findAndRegisterModules();

        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(mapper, Object.class);
        return serializer;
    }
}
