package com.yunqi.starter.mybatis.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * 数据库初始化组件
 * 应用启动时自动执行建表脚本
 *
 * @author Nexus
 */
@Slf4j
@Component
public class DatabaseInitializer {

    private final DataSource dataSource;

    @Value("${db.auto-init:true}")
    private boolean autoInit;

    @Value("classpath:db/schema.sql")
    private Resource schemaScript;

    public DatabaseInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 初始化数据库
     */
    @PostConstruct
    public void init() {
        if (!autoInit) {
            log.info("数据库自动初始化已关闭");
            return;
        }

        try {
            log.info("开始执行数据库初始化脚本...");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(schemaScript);
            // 遇到错误继续执行
            populator.setContinueOnError(true);
            // 设置分隔符为分号
            populator.setSeparator(";");
            populator.execute(dataSource);
            log.info("数据库初始化完成");
        } catch (Exception e) {
            log.warn("数据库初始化脚本执行失败（表可能已存在）: {}", e.getMessage());
        }
    }

}
