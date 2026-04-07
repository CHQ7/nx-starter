package com.yunqi.starter.oss.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * OSS配置属性
 *
 * @author nx
 */
@Data
@ConfigurationProperties(prefix = "oss")
public class OssProperties {

    /**
     * 是否开启
     */
    private boolean enabled = false;

    /**
     * 存储类型（minio、aliyun、tencent、qiniu）
     */
    private String type = "minio";

    /**
     * 服务端点
     */
    private String endpoint;

    /**
     * 自定义域名
     */
    private String domain;

    /**
     * 访问密钥
     */
    private String accessKey;

    /**
     * 秘密密钥
     */
    private String secretKey;

    /**
     * 存储桶名称
     */
    private String bucketName;

    /**
     * 区域
     */
    private String region;

    /**
     * 前缀
     */
    private String prefix = "upload";

    /**
     * 是否使用HTTPS
     */
    private String isHttps = "N";

    /**
     * 访问策略（0=私有，1=公共读，2=公共读写）
     */
    private Integer accessPolicy = 1;
}
