package com.yunqi.starter.mybatis.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * <p>
 * 用于标记需要数据权限控制的Mapper方法
 *
 * @author nx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {

    /**
     * 部门表别名
     */
    String deptAlias() default "";

    /**
     * 用户表别名
     */
    String userAlias() default "";

    /**
     * 部门ID字段名
     */
    String deptIdColumn() default "dept_id";

    /**
     * 用户ID字段名
     */
    String userIdColumn() default "create_by";
}
