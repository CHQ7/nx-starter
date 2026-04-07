package com.yunqi.starter.oss.factory;

import com.yunqi.starter.oss.core.OssClient;
import com.yunqi.starter.oss.core.S3OssClient;
import com.yunqi.starter.oss.properties.OssProperties;
import lombok.extern.slf4j.Slf4j;

/**
 * OSS客户端工厂
 *
 * @author nx
 */
@Slf4j
public class OssFactory {

    private static OssClient ossClient;

    /**
     * 获取OSS客户端
     */
    public static OssClient getClient(OssProperties properties) {
        if (ossClient == null) {
            synchronized (OssFactory.class) {
                if (ossClient == null) {
                    ossClient = createClient(properties);
                }
            }
        }
        return ossClient;
    }

    /**
     * 创建OSS客户端
     */
    private static OssClient createClient(OssProperties properties) {
        if (!properties.isEnabled()) {
            throw new IllegalStateException("OSS未启用，请检查配置");
        }

        String type = properties.getType();
        log.info("初始化OSS客户端，类型: {}", type);

        return switch (type.toLowerCase()) {
            case "minio", "aliyun", "tencent", "qiniu", "s3" -> new S3OssClient(properties);
            default -> throw new IllegalArgumentException("不支持的OSS类型: " + type);
        };
    }
}
