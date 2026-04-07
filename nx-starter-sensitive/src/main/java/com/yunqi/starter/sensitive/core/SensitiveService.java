package com.yunqi.starter.sensitive.core;

/**
 * 脱敏服务接口
 * <p>
 * 可自定义实现更复杂的脱敏逻辑
 *
 * @author nx
 */
public interface SensitiveService {

    /**
     * 是否脱敏
     *
     * @return true=脱敏，false=不脱敏
     */
    boolean isSensitive();

    /**
     * 执行脱敏
     *
     * @param value 原始值
     * @return 脱敏后的值
     */
    String desensitize(String value);
}
