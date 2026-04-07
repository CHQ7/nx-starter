package com.yunqi.starter.oss.entity;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 分片上传任务
 * <p>
 * 记录分片上传的进度和状态
 *
 * @author nx
 */
@Data
@Builder
public class MultipartUploadTask {

    /**
     * 任务ID
     */
    private String taskId;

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
     * 分片大小（字节），默认5MB
     */
    private Integer chunkSize;

    /**
     * 总分片数
     */
    private Integer totalChunks;

    /**
     * 已上传的分片索引列表
     */
    private List<Integer> uploadedChunks;

    /**
     * 分片ETag映射（分片索引 -> ETag）
     */
    private Map<Integer, String> chunkEtags;

    /**
     * S3 Upload ID
     */
    private String uploadId;

    /**
     * 状态：INIT（初始化）、UPLOADING（上传中）、COMPLETED（完成）、ABORTED（已取消）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 存储桶名称
     */
    private String bucketName;

    /**
     * 文件路径（key）
     */
    private String filePath;

    /**
     * 是否已完成
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    /**
     * 是否已取消
     */
    public boolean isAborted() {
        return "ABORTED".equals(status);
    }

    /**
     * 获取已上传分片数
     */
    public int getUploadedChunkCount() {
        return uploadedChunks != null ? uploadedChunks.size() : 0;
    }

    /**
     * 获取上传进度（百分比）
     */
    public int getProgress() {
        if (totalChunks == null || totalChunks == 0) {
            return 0;
        }
        return (int) ((getUploadedChunkCount() * 100.0) / totalChunks);
    }

    /**
     * 检查分片是否已上传
     */
    public boolean isChunkUploaded(int chunkIndex) {
        return uploadedChunks != null && uploadedChunks.contains(chunkIndex);
    }
}
