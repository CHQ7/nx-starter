package com.yunqi.starter.oss.config;

import com.yunqi.starter.oss.core.OssClient;
import com.yunqi.starter.oss.factory.OssFactory;
import com.yunqi.starter.oss.properties.OssProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * OSS自动配置
 *
 * @author nx
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(OssProperties.class)
@ConditionalOnProperty(prefix = "oss", name = "enabled", havingValue = "true")
public class OssAutoConfiguration {

    private final OssProperties ossProperties;

    @Bean
    public OssClient ossClient() {
        log.info("初始化OSS客户端，类型: {}，端点: {}", ossProperties.getType(), ossProperties.getEndpoint());
        return OssFactory.getClient(ossProperties);
    }
}
