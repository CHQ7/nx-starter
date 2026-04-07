package com.yunqi.starter.sensitive.utils;

import com.yunqi.starter.sensitive.core.SensitiveStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 脱敏工具类单元测试
 *
 * @author nx
 */
@DisplayName("脱敏工具类测试")
class SensitiveUtilTest {

    @Test
    @DisplayName("使用策略脱敏")
    void desensitizeWithStrategy() {
        assertEquals("138****8888", SensitiveUtil.desensitize("13812348888", SensitiveStrategy.PHONE));
        assertNull(SensitiveUtil.desensitize(null, SensitiveStrategy.PHONE));
        assertNull(SensitiveUtil.desensitize("13812348888", null));
    }

    @Test
    @DisplayName("使用正则自定义脱敏")
    void desensitizeWithRegex() {
        // 只显示后4位
        assertEquals("****5678", SensitiveUtil.desensitize("12345678", "\\d+", "****5678"));
        // 正则为空返回原值
        assertEquals("12345678", SensitiveUtil.desensitize("12345678", "", "****"));
    }

    @Test
    @DisplayName("手机号脱敏快捷方法")
    void phone() {
        assertEquals("138****8888", SensitiveUtil.phone("13812348888"));
        assertNull(SensitiveUtil.phone(null));
    }

    @Test
    @DisplayName("身份证脱敏快捷方法")
    void idCard() {
        assertEquals("110101********1234", SensitiveUtil.idCard("110101199001011234"));
        assertNull(SensitiveUtil.idCard(null));
    }

    @Test
    @DisplayName("邮箱脱敏快捷方法")
    void email() {
        assertEquals("t***@qq.com", SensitiveUtil.email("test@qq.com"));
        assertNull(SensitiveUtil.email(null));
    }

    @Test
    @DisplayName("银行卡脱敏快捷方法")
    void bankCard() {
        assertEquals("6222************1234", SensitiveUtil.bankCard("62220012345678901234"));
        assertNull(SensitiveUtil.bankCard(null));
    }

    @Test
    @DisplayName("姓名脱敏快捷方法")
    void name() {
        assertEquals("张**", SensitiveUtil.name("张三"));
        assertNull(SensitiveUtil.name(null));
    }

    @Test
    @DisplayName("地址脱敏快捷方法")
    void address() {
        assertEquals("北京市********海淀区", SensitiveUtil.address("北京市朝阳区三里屯海淀区"));
        assertNull(SensitiveUtil.address(null));
    }

    @Test
    @DisplayName("密码脱敏快捷方法")
    void password() {
        assertEquals("******", SensitiveUtil.password("secret123"));
        assertNull(SensitiveUtil.password(null));
    }

    @Test
    @DisplayName("车牌号脱敏快捷方法")
    void plateNumber() {
        assertEquals("京A*****12", SensitiveUtil.plateNumber("京A1234512"));
        assertNull(SensitiveUtil.plateNumber(null));
    }

    @Test
    @DisplayName("IP地址脱敏快捷方法")
    void ip() {
        assertEquals("192.***.*.1", SensitiveUtil.ip("192.168.0.1"));
        assertNull(SensitiveUtil.ip(null));
    }

    @Test
    @DisplayName("生日脱敏快捷方法")
    void birthday() {
        assertEquals("1990-**-**", SensitiveUtil.birthday("1990-05-20"));
        assertNull(SensitiveUtil.birthday(null));
    }

    @Test
    @DisplayName("护照号脱敏快捷方法")
    void passport() {
        assertEquals("E********", SensitiveUtil.passport("E12345678"));
        assertNull(SensitiveUtil.passport(null));
    }

    @Test
    @DisplayName("港澳通行证脱敏快捷方法")
    void hkMacao() {
        assertEquals("C********", SensitiveUtil.hkMacao("C12345678"));
        assertNull(SensitiveUtil.hkMacao(null));
    }

    @Test
    @DisplayName("隐藏所有字符")
    void hideAll() {
        assertEquals("*********", SensitiveUtil.hideAll("sensitive"));
        assertEquals("***", SensitiveUtil.hideAll("abc"));
        assertNull(SensitiveUtil.hideAll(null));
        assertEquals("", SensitiveUtil.hideAll(""));
    }

    @Test
    @DisplayName("只显示前n个字符")
    void showFirst() {
        assertEquals("abc***", SensitiveUtil.showFirst("abcdef", 3));
        assertEquals("ab***", SensitiveUtil.showFirst("ab", 3)); // 长度不足
        assertNull(SensitiveUtil.showFirst(null, 3));
        assertEquals("test", SensitiveUtil.showFirst("test", 0)); // n=0返回原值
    }

    @Test
    @DisplayName("只显示后n个字符")
    void showLast() {
        assertEquals("***def", SensitiveUtil.showLast("abcdef", 3));
        assertEquals("***ab", SensitiveUtil.showLast("ab", 3)); // 长度不足
        assertNull(SensitiveUtil.showLast(null, 3));
    }

    @Test
    @DisplayName("只显示前后各n个字符")
    void showBothEnds() {
        assertEquals("ab***ef", SensitiveUtil.showBothEnds("abcdefg", 2));
        assertEquals("a***g", SensitiveUtil.showBothEnds("abcdef", 2)); // 长度刚好
        assertEquals("a***b", SensitiveUtil.showBothEnds("ab", 2)); // 长度不足
        assertNull(SensitiveUtil.showBothEnds(null, 3));
    }
}
