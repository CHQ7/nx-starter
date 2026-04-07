package com.yunqi.starter.core.utils;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码加密工具类
 *
 * @author Nexus
 */
public class PasswordUtils {

    /**
     * BCrypt 密码加密
     *
     * @param password 明文密码
     * @return 加密后的密码
     */
    public static String encrypt(String password) {
        if (password == null || password.isEmpty()) {
            return null;
        }
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * BCrypt 密码验证
     *
     * @param password 明文密码
     * @param hashed   加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String password, String hashed) {
        if (password == null || hashed == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hashed);
        } catch (Exception e) {
            // 如果 hashed 不是合法的 BCrypt 格式，退回到明文比较
            return password.equals(hashed);
        }
    }

    /**
     * 判断密码是否是 BCrypt 加密格式
     *
     * @param password 密码
     * @return true 如果是 BCrypt 格式
     */
    public static boolean isBCrypt(String password) {
        return password != null && password.startsWith("$2a$");
    }
}
