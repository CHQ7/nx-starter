package com.yunqi.starter.sensitive.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 脱敏策略单元测试
 *
 * @author nx
 */
@DisplayName("脱敏策略测试")
class SensitiveStrategyTest {

    @Test
    @DisplayName("手机号脱敏")
    void phone() {
        assertEquals("138****8888", SensitiveStrategy.PHONE.apply("13812348888"));
        assertEquals("138****8888", SensitiveStrategy.PHONE.apply("13812348888"));
        assertNull(SensitiveStrategy.PHONE.apply(null));
        assertEquals("", SensitiveStrategy.PHONE.apply(""));
    }

    @Test
    @DisplayName("身份证脱敏")
    void idCard() {
        assertEquals("110101********1234", SensitiveStrategy.ID_CARD.apply("110101199001011234"));
        assertEquals("310101********5678", SensitiveStrategy.ID_CARD.apply("310101198505155678"));
        assertNull(SensitiveStrategy.ID_CARD.apply(null));
    }

    @Test
    @DisplayName("邮箱脱敏")
    void email() {
        assertEquals("t***@qq.com", SensitiveStrategy.EMAIL.apply("test@qq.com"));
        assertEquals("a***@gmail.com", SensitiveStrategy.EMAIL.apply("admin@gmail.com"));
        assertNull(SensitiveStrategy.EMAIL.apply(null));
    }

    @Test
    @DisplayName("银行卡脱敏")
    void bankCard() {
        assertEquals("6222************1234", SensitiveStrategy.BANK_CARD.apply("62220012345678901234"));
        assertNull(SensitiveStrategy.BANK_CARD.apply(null));
    }

    @Test
    @DisplayName("姓名脱敏")
    void name() {
        assertEquals("张**", SensitiveStrategy.NAME.apply("张三"));
        assertEquals("李**", SensitiveStrategy.NAME.apply("李小四"));
        assertNull(SensitiveStrategy.NAME.apply(null));
    }

    @Test
    @DisplayName("地址脱敏")
    void address() {
        assertEquals("北京市********海淀区", SensitiveStrategy.ADDRESS.apply("北京市朝阳区三里屯海淀区"));
        assertNull(SensitiveStrategy.ADDRESS.apply(null));
    }

    @Test
    @DisplayName("密码脱敏")
    void password() {
        assertEquals("******", SensitiveStrategy.PASSWORD.apply("password123"));
        assertEquals("******", SensitiveStrategy.PASSWORD.apply("123456"));
        assertNull(SensitiveStrategy.PASSWORD.apply(null));
    }

    @Test
    @DisplayName("车牌号脱敏")
    void plateNumber() {
        assertEquals("京A*****12", SensitiveStrategy.PLATE_NUMBER.apply("京A1234512"));
        assertEquals("沪B*****88", SensitiveStrategy.PLATE_NUMBER.apply("沪BC123488"));
        assertEquals("粤C*****99", SensitiveStrategy.PLATE_NUMBER.apply("粤C8888899"));
        // 短车牌号不处理
        assertEquals("京A1", SensitiveStrategy.PLATE_NUMBER.apply("京A1"));
        assertNull(SensitiveStrategy.PLATE_NUMBER.apply(null));
    }

    @Test
    @DisplayName("IP地址脱敏")
    void ip() {
        assertEquals("192.***.*.1", SensitiveStrategy.IP.apply("192.168.0.1"));
        assertEquals("10.***.*.100", SensitiveStrategy.IP.apply("10.0.0.100"));
        assertNull(SensitiveStrategy.IP.apply(null));
    }

    @Test
    @DisplayName("生日脱敏")
    void birthday() {
        assertEquals("1990-**-**", SensitiveStrategy.BIRTHDAY.apply("1990-05-20"));
        assertEquals("2000-**-**", SensitiveStrategy.BIRTHDAY.apply("2000/12/31"));
        assertNull(SensitiveStrategy.BIRTHDAY.apply(null));
    }

    @Test
    @DisplayName("护照号脱敏")
    void passport() {
        assertEquals("E********", SensitiveStrategy.PASSPORT.apply("E12345678"));
        assertEquals("G********", SensitiveStrategy.PASSPORT.apply("G87654321"));
        assertNull(SensitiveStrategy.PASSPORT.apply(null));
    }

    @Test
    @DisplayName("港澳通行证脱敏")
    void hkMacao() {
        assertEquals("C********", SensitiveStrategy.HK_MACAO.apply("C12345678"));
        assertEquals("H********", SensitiveStrategy.HK_MACAO.apply("H87654321"));
        assertNull(SensitiveStrategy.HK_MACAO.apply(null));
    }

    @Test
    @DisplayName("自定义策略")
    void custom() {
        // 自定义策略返回原值
        assertEquals("anything", SensitiveStrategy.CUSTOM.apply("anything"));
        assertNull(SensitiveStrategy.CUSTOM.apply(null));
    }
}
