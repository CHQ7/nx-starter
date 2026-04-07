package com.yunqi.starter.sensitive.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunqi.starter.sensitive.core.SensitiveStrategy;
import com.yunqi.starter.sensitive.handler.SensitiveHandler;

import java.lang.annotation.*;

/**
 * 数据脱敏注解
 *
 * @author nx
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveHandler.class)
public @interface Sensitive {

    /**
     * 脱敏策略
     */
    SensitiveStrategy strategy();
}
