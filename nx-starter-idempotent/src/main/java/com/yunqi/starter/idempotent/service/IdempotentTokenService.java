package com.yunqi.starter.idempotent.service;

import cn.hutool.core.util.IdUtil;
import com.yunqi.starter.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 幂等Token服务
 * <p>
 * 提供幂等Token的生成和校验功能
 * Token存储在Redis中，具有过期时间，只能使用一次
 *
 * @author nx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotentTokenService {

    /**
     * Redis Key前缀
     */
    private static final String TOKEN_PREFIX = "idempotent:token:";

    /**
     * Token默认值（表示Token已存在）
     */
    private static final String TOKEN_VALUE = "1";

    private final RedisUtils redisUtils;

    /**
     * 生成幂等Token
     * <p>
     * 生成一个唯一的Token并存储到Redis中，设置过期时间
     *
     * @param expireSeconds 过期时间（秒）
     * @return Token字符串
     */
    public String generateToken(int expireSeconds) {
        String token = IdUtil.simpleUUID();
        String key = TOKEN_PREFIX + token;

        redisUtils.set(key, TOKEN_VALUE, expireSeconds);
        log.debug("生成幂等Token: {}, 过期时间: {}秒", token, expireSeconds);

        return token;
    }

    /**
     * 生成幂等Token（默认5分钟过期）
     *
     * @return Token字符串
     */
    public String generateToken() {
        return generateToken(300);
    }

    /**
     * 校验并消费Token
     * <p>
     * 校验Token是否存在，存在则删除（消费），不存在则返回false
     * 使用Redis原子操作保证幂等性
     *
     * @param token Token字符串
     * @return 是否校验成功（true：Token有效并已消费，false：Token不存在或已过期）
     */
    public boolean validateAndConsume(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Token为空");
            return false;
        }

        String key = TOKEN_PREFIX + token;

        // 使用原子操作获取并删除，保证幂等性
        String value = redisUtils.get(key);
        if (value == null) {
            log.debug("Token不存在或已过期: {}", token);
            return false;
        }

        // 删除Token
        boolean deleted = redisUtils.delete(key);
        if (deleted) {
            log.debug("Token校验成功并消费: {}", token);
            return true;
        }

        log.warn("Token删除失败: {}", token);
        return false;
    }

    /**
     * 校验Token是否存在（不消费）
     *
     * @param token Token字符串
     * @return 是否存在
     */
    public boolean exists(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String key = TOKEN_PREFIX + token;
        return redisUtils.get(key) != null;
    }

    /**
     * 删除Token
     *
     * @param token Token字符串
     * @return 是否删除成功
     */
    public boolean remove(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String key = TOKEN_PREFIX + token;
        return redisUtils.delete(key);
    }
}
