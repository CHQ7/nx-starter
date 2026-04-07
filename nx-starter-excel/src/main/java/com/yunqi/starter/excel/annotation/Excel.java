package com.yunqi.starter.excel.annotation;

import cn.idev.excel.converters.Converter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel 字段注解
 * <p>
 * 用于配置 Excel 导入导出时的字段属性
 *
 * @author nx
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Excel {

    /**
     * 导出到 Excel 中的列名
     */
    String name() default "";

    /**
     * 列宽
     */
    int width() default 0;

    /**
     * 列排序，数值小的排在前面
     */
    int sort() default Integer.MAX_VALUE;

    /**
     * 日期格式，如：yyyy-MM-dd HH:mm:ss
     */
    String dateFormat() default "";

    /**
     * 字典类型，如：sys_user_sex
     */
    String dictType() default "";

    /**
     * 读取时的转换器
     */
    @SuppressWarnings("rawtypes")
    Class<? extends Converter> readConverter() default Converter.class;

    /**
     * 写入时的转换器
     */
    @SuppressWarnings("rawtypes")
    Class<? extends Converter> writeConverter() default Converter.class;

    /**
     * 导入时是否必填
     */
    boolean required() default false;

    /**
     * 正则表达式校验
     */
    String regex() default "";

    /**
     * 正则校验失败时的错误提示
     */
    String message() default "";

    /**
     * 是否导出
     */
    boolean export() default true;

    /**
     * 是否导入
     */
    boolean import_() default true;

    /**
     * 默认值
     */
    String defaultValue() default "";

    /**
     * 提示信息
     */
    String prompt() default "";

    /**
     * 示例值（用于模板导出）
     */
    String example() default "";
}
