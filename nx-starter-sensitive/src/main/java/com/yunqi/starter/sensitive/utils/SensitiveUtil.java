package com.yunqi.starter.sensitive.utils;

import com.yunqi.starter.sensitive.core.SensitiveStrategy;

import java.util.regex.Pattern;

/**
 * 脱敏工具类
 *
 * @author nx
 */
public class SensitiveUtil {

    /**
     * 使用指定策略脱敏
     *
     * @param value    原始值
     * @param strategy 脱敏策略
     * @return 脱敏后的值
     */
    public static String desensitize(String value, SensitiveStrategy strategy) {
        if (value == null || value.isEmpty() || strategy == null) {
            return value;
        }
        return strategy.apply(value);
    }

    /**
     * 使用正则表达式自定义脱敏
     *
     * @param value        原始值
     * @param regex        匹配正则
     * @param replacement  替换表达式
     * @return 脱敏后的值
     */
    public static String desensitize(String value, String regex, String replacement) {
        if (value == null || value.isEmpty() || regex == null || regex.isEmpty()) {
            return value;
        }
        return value.replaceAll(regex, replacement);
    }

    /**
     * 手机号脱敏
     *
     * @param phone 手机号
     * @return 脱敏后的手机号，如：138****8888
     */
    public static String phone(String phone) {
        return desensitize(phone, SensitiveStrategy.PHONE);
    }

    /**
     * 身份证脱敏
     *
     * @param idCard 身份证号
     * @return 脱敏后的身份证，如：110101********1234
     */
    public static String idCard(String idCard) {
        return desensitize(idCard, SensitiveStrategy.ID_CARD);
    }

    /**
     * 邮箱脱敏
     *
     * @param email 邮箱
     * @return 脱敏后的邮箱，如：t***@qq.com
     */
    public static String email(String email) {
        return desensitize(email, SensitiveStrategy.EMAIL);
    }

    /**
     * 银行卡脱敏
     *
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号，如：6222************8888
     */
    public static String bankCard(String bankCard) {
        return desensitize(bankCard, SensitiveStrategy.BANK_CARD);
    }

    /**
     * 姓名脱敏
     *
     * @param name 姓名
     * @return 脱敏后的姓名，如：张**
     */
    public static String name(String name) {
        return desensitize(name, SensitiveStrategy.NAME);
    }

    /**
     * 地址脱敏
     *
     * @param address 地址
     * @return 脱敏后的地址，如：北京市********区**号
     */
    public static String address(String address) {
        return desensitize(address, SensitiveStrategy.ADDRESS);
    }

    /**
     * 密码脱敏（全部隐藏）
     *
     * @param password 密码
     * @return ******
     */
    public static String password(String password) {
        return desensitize(password, SensitiveStrategy.PASSWORD);
    }

    /**
     * 车牌号脱敏
     *
     * @param plateNumber 车牌号
     * @return 脱敏后的车牌号，如：京A*****12
     */
    public static String plateNumber(String plateNumber) {
        return desensitize(plateNumber, SensitiveStrategy.PLATE_NUMBER);
    }

    /**
     * IP地址脱敏
     *
     * @param ip IP地址
     * @return 脱敏后的IP，如：192.***.*.1
     */
    public static String ip(String ip) {
        return desensitize(ip, SensitiveStrategy.IP);
    }

    /**
     * 生日脱敏
     *
     * @param birthday 生日
     * @return 脱敏后的生日，如：1990-**-**
     */
    public static String birthday(String birthday) {
        return desensitize(birthday, SensitiveStrategy.BIRTHDAY);
    }

    /**
     * 护照号脱敏
     *
     * @param passport 护照号
     * @return 脱敏后的护照号，如：E********
     */
    public static String passport(String passport) {
        return desensitize(passport, SensitiveStrategy.PASSPORT);
    }

    /**
     * 港澳通行证脱敏
     *
     * @param hkMacao 港澳通行证号
     * @return 脱敏后的通行证号，如：C********
     */
    public static String hkMacao(String hkMacao) {
        return desensitize(hkMacao, SensitiveStrategy.HK_MACAO);
    }

    /**
     * 隐藏所有字符（用于高度敏感信息）
     *
     * @param value 原始值
     * @return 全部为*的字符串，长度与原始值相同
     */
    public static String hideAll(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return "*".repeat(value.length());
    }

    /**
     * 只显示前n个字符
     *
     * @param value 原始值
     * @param n     显示前n个字符
     * @return 前n个字符 + ***
     */
    public static String showFirst(String value, int n) {
        if (value == null || value.isEmpty() || n <= 0) {
            return value;
        }
        if (value.length() <= n) {
            return value + "***";
        }
        return value.substring(0, n) + "***";
    }

    /**
     * 只显示后n个字符
     *
     * @param value 原始值
     * @param n     显示后n个字符
     * @return *** + 后n个字符
     */
    public static String showLast(String value, int n) {
        if (value == null || value.isEmpty() || n <= 0) {
            return value;
        }
        if (value.length() <= n) {
            return "***" + value;
        }
        return "***" + value.substring(value.length() - n);
    }

    /**
     * 只显示前后各n个字符，中间脱敏
     *
     * @param value 原始值
     * @param n     前后保留的字符数
     * @return 前n个 + *** + 后n个
     */
    public static String showBothEnds(String value, int n) {
        if (value == null || value.isEmpty() || n <= 0) {
            return value;
        }
        if (value.length() <= n * 2) {
            return value.charAt(0) + "***" + value.charAt(value.length() - 1);
        }
        return value.substring(0, n) + "***" + value.substring(value.length() - n);
    }
}
