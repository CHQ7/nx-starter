package com.yunqi.starter.redis.cache;

import cn.hutool.core.util.StrUtil;

import java.util.StringJoiner;

/**
 * 缓存 Key 构建器
 *
 * 提供统一的缓存 Key 构建方式
 *
 * @author yunqi
 */
public class CacheKeyBuilder {

    /**
     * 分隔符
     */
    private static final String SEPARATOR = ":";

    /**
     * 前缀
     */
    private final String prefix;

    /**
     * 模块名
     */
    private final String module;

    /**
     * 构建器
     */
    private final StringJoiner joiner;

    /**
     * 私有构造函数
     */
    private CacheKeyBuilder(String prefix, String module) {
        this.prefix = prefix;
        this.module = module;
        this.joiner = new StringJoiner(SEPARATOR);
        if (StrUtil.isNotBlank(prefix)) {
            this.joiner.add(prefix);
        }
        if (StrUtil.isNotBlank(module)) {
            this.joiner.add(module);
        }
    }

    /**
     * 创建构建器
     *
     * @param module 模块名
     * @return CacheKeyBuilder
     */
    public static CacheKeyBuilder of(String module) {
        return new CacheKeyBuilder("nx", module);
    }

    /**
     * 创建构建器（自定义前缀）
     *
     * @param prefix 前缀
     * @param module 模块名
     * @return CacheKeyBuilder
     */
    public static CacheKeyBuilder of(String prefix, String module) {
        return new CacheKeyBuilder(prefix, module);
    }

    /**
     * 添加节点
     *
     * @param node 节点
     * @return CacheKeyBuilder
     */
    public CacheKeyBuilder add(String node) {
        if (StrUtil.isNotBlank(node)) {
            this.joiner.add(node);
        }
        return this;
    }

    /**
     * 添加多个节点
     *
     * @param nodes 节点数组
     * @return CacheKeyBuilder
     */
    public CacheKeyBuilder add(String... nodes) {
        for (String node : nodes) {
            if (StrUtil.isNotBlank(node)) {
                this.joiner.add(node);
            }
        }
        return this;
    }

    /**
     * 添加 ID
     *
     * @param id ID
     * @return CacheKeyBuilder
     */
    public CacheKeyBuilder id(Object id) {
        this.joiner.add(String.valueOf(id));
        return this;
    }

    /**
     * 构建 Key
     *
     * @return Key 字符串
     */
    public String build() {
        return this.joiner.toString();
    }

    // ==================== 预定义模块 ====================

    /**
     * 用户模块
     */
    public static CacheKeyBuilder user() {
        return of("user");
    }

    /**
     * 认证模块
     */
    public static CacheKeyBuilder auth() {
        return of("auth");
    }

    /**
     * 字典模块
     */
    public static CacheKeyBuilder dict() {
        return of("dict");
    }

    /**
     * 配置模块
     */
    public static CacheKeyBuilder config() {
        return of("config");
    }

    /**
     * 角色模块
     */
    public static CacheKeyBuilder role() {
        return of("role");
    }

    /**
     * 菜单模块
     */
    public static CacheKeyBuilder menu() {
        return of("menu");
    }

    /**
     * 部门模块
     */
    public static CacheKeyBuilder dept() {
        return of("dept");
    }

    /**
     * 岗位模块
     */
    public static CacheKeyBuilder post() {
        return of("post");
    }

    @Override
    public String toString() {
        return build();
    }
}
