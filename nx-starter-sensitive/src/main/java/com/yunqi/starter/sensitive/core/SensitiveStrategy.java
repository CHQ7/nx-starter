package com.yunqi.starter.sensitive.core;

import lombok.Getter;

import java.util.function.Function;

/**
 * 脱敏策略枚举
 *
 * @author nx
 */
@Getter
public enum SensitiveStrategy {

    /**
     * 手机号：138****1234
     */
    PHONE(s -> s.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2")),

    /**
     * 身份证：110101********1234
     */
    ID_CARD(s -> s.replaceAll("(\\d{6})\\d{8}(\\d{4})", "$1********$2")),

    /**
     * 邮箱：t***@qq.com
     */
    EMAIL(s -> s.replaceAll("(\\S{1})\\S+(@\\S+)", "$1***$2")),

    /**
     * 银行卡：6222************1234
     */
    BANK_CARD(s -> s.replaceAll("(\\d{4})\\d+(\\d{4})", "$1************$2")),

    /**
     * 姓名：张**
     */
    NAME(s -> s.replaceAll("(\\S{1})\\S+", "$1**")),

    /**
     * 地址：北京市********
     */
    ADDRESS(s -> s.replaceAll("(\\S{3})\\S+(\\S{3})", "$1********$2")),

    /**
     * 密码：******
     */
    PASSWORD(s -> "******"),

    /**
     * 车牌号：京A*****12
     */
    PLATE_NUMBER(s -> {
        if (s.length() < 7) {
            return s;
        }
        // 保留前2位（省份+字母），中间脱敏，保留最后2位
        return s.replaceAll("([\\u4e00-\\u9fa5][A-Z])[A-Z0-9]+([A-Z0-9]{2})", "$1*****$2");
    }),

    /**
     * IP地址：192.***.*.1
     */
    IP(s -> s.replaceAll("(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})", "$1.***.*.$4")),

    /**
     * 生日：1990-**-**
     */
    BIRTHDAY(s -> s.replaceAll("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})", "$1-**-**")),

    /**
     * 护照号：E********
     */
    PASSPORT(s -> s.replaceAll("([A-Z])\\w+", "$1********")),

    /**
     * 港澳通行证：C********
     */
    HK_MACAO(s -> s.replaceAll("([A-Z])\\w+", "$1********")),

    /**
     * 自定义（需配合 desensitizer 使用）
     */
    CUSTOM(null);

    private final Function<String, String> desensitizer;

    SensitiveStrategy(Function<String, String> desensitizer) {
        this.desensitizer = desensitizer;
    }

    public String apply(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return desensitizer != null ? desensitizer.apply(value) : value;
    }
}
