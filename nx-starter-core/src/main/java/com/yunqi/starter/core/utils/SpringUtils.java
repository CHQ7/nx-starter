package com.yunqi.starter.core.utils;

import cn.hutool.extra.spring.SpringUtil;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Spring工具类
 *
 * @author nx
 */
@Component
public class SpringUtils extends SpringUtil {

    /**
     * 获取应用上下文
     */
    public static ApplicationContext context() {
        return getApplicationContext();
    }

    /**
     * 获取aop代理对象
     *
     * @param invoker 目标对象
     * @return 代理对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAopProxy(T invoker) {
        return (T) AopContext.currentProxy();
    }

    /**
     * 判断Bean是否存在
     *
     * @param name Bean名称
     * @return true 存在 false 不存在
     */
    public static boolean containsBean(String name) {
        return getApplicationContext().containsBean(name);
    }

    /**
     * 判断Bean是否为单例
     *
     * @param name Bean名称
     * @return true 单例 false 非单例
     */
    public static boolean isSingleton(String name) throws NoSuchBeanDefinitionException {
        return getApplicationContext().isSingleton(name);
    }

    /**
     * 获取Bean的作用域
     *
     * @param name Bean名称
     * @return 作用域
     */
    public static String getType(String name) throws NoSuchBeanDefinitionException {
        return getApplicationContext().getType(name).getName();
    }

}
