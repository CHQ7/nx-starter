package com.yunqi.starter.redis.config;

import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Redisson 配置类
 *
 * 支持单机、哨兵、集群模式
 *
 * @author yunqi
 */
@Slf4j
@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private Integer port;

    @Value("${spring.data.redis.password:}")
    private String password;

    @Value("${spring.data.redis.database:0}")
    private Integer database;

    @Value("${spring.data.redis.timeout:10s}")
    private String timeout;

    /**
     * Redis 模式：single（单机）、sentinel（哨兵）、cluster（集群）
     */
    @Value("${spring.data.redis.mode:single}")
    private String mode;

    /**
     * 哨兵模式配置
     */
    @Value("${spring.data.redis.sentinel.master:mymaster}")
    private String sentinelMaster;

    @Value("${spring.data.redis.sentinel.nodes:}")
    private List<String> sentinelNodes;

    /**
     * 集群模式配置
     */
    @Value("${spring.data.redis.cluster.nodes:}")
    private List<String> clusterNodes;

    @Bean
    @ConditionalOnMissingBean(RedissonClient.class)
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.setCodec(new JsonJacksonCodec());

        switch (mode) {
            case "sentinel" -> configureSentinel(config);
            case "cluster" -> configureCluster(config);
            default -> configureSingle(config);
        }

        RedissonClient client = Redisson.create(config);
        log.info("Redisson client initialized, mode: {}", mode);
        return client;
    }

    /**
     * 配置单机模式
     */
    private void configureSingle(Config config) {
        SingleServerConfig serverConfig = config.useSingleServer()
                .setAddress("redis://" + host + ":" + port)
                .setDatabase(database)
                .setTimeout(parseTimeout(timeout));

        if (password != null && !password.isEmpty()) {
            serverConfig.setPassword(password);
        }

        log.info("Redisson single mode configured: {}:{}, database: {}", host, port, database);
    }

    /**
     * 配置哨兵模式
     */
    private void configureSentinel(Config config) {
        if (sentinelNodes == null || sentinelNodes.isEmpty()) {
            throw new IllegalStateException("Sentinel nodes must be configured for sentinel mode");
        }

        config.useSentinelServers()
                .setMasterName(sentinelMaster)
                .addSentinelAddress(sentinelNodes.toArray(new String[0]))
                .setDatabase(database)
                .setTimeout(parseTimeout(timeout));

        if (password != null && !password.isEmpty()) {
            config.useSentinelServers().setPassword(password);
        }

        log.info("Redisson sentinel mode configured, master: {}", sentinelMaster);
    }

    /**
     * 配置集群模式
     */
    private void configureCluster(Config config) {
        if (clusterNodes == null || clusterNodes.isEmpty()) {
            throw new IllegalStateException("Cluster nodes must be configured for cluster mode");
        }

        config.useClusterServers()
                .addNodeAddress(clusterNodes.toArray(new String[0]))
                .setTimeout(parseTimeout(timeout));

        if (password != null && !password.isEmpty()) {
            config.useClusterServers().setPassword(password);
        }

        log.info("Redisson cluster mode configured, nodes: {}", clusterNodes.size());
    }

    /**
     * 解析超时时间配置
     */
    private int parseTimeout(String timeoutStr) {
        if (timeoutStr.endsWith("ms")) {
            return Integer.parseInt(timeoutStr.substring(0, timeoutStr.length() - 2));
        } else if (timeoutStr.endsWith("s")) {
            return Integer.parseInt(timeoutStr.substring(0, timeoutStr.length() - 1)) * 1000;
        } else {
            return Integer.parseInt(timeoutStr);
        }
    }
}
