package com.yunqi.starter.oss.entity;

import lombok.Builder;
import lombok.Data;

/**
 * 上传结果
 *
 * @author nx
 */
@Data
@Builder
public class UploadResult {

    /**
     * 文件URL
     */
    private String url;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 原始文件名
     */
    private String originalFileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String contentType;

    /**
     * 存储桶名称
     */
    private String bucketName;

    /**
     * 文件路径
     */
    private String filePath;
}
