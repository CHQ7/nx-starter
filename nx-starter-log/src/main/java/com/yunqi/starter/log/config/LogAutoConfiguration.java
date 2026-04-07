package com.yunqi.starter.log.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 日志模块自动配置
 * <p>
 * 启用异步支持和定时任务
 *
 * @author nx
 */
@Configuration
@EnableAsync
@EnableScheduling
public class LogAutoConfiguration {
}
