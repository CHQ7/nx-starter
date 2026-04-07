package com.yunqi.starter.oss.core;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FastByteArrayOutputStream;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.oss.entity.MultipartUploadTask;
import com.yunqi.starter.oss.entity.UploadResult;
import com.yunqi.starter.oss.properties.OssProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Date;

/**
 * S3协议OSS客户端实现（兼容MinIO、阿里云OSS、腾讯云COS等）
 *
 * @author nx
 */
@Slf4j
public class S3OssClient implements OssClient {

    private final OssProperties properties;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public S3OssClient(OssProperties properties) {
        this.properties = properties;
        this.s3Client = initS3Client();
        this.s3Presigner = initS3Presigner();
        createBucketIfNotExists();
    }

    private S3Client initS3Client() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                properties.getAccessKey(),
                properties.getSecretKey()
        );

        S3Configuration serviceConfiguration = S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .build();

        return S3Client.builder()
                .endpointOverride(URI.create(properties.getEndpoint()))
                .region(Region.of(StrUtil.blankToDefault(properties.getRegion(), "us-east-1")))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(serviceConfiguration)
                .build();
    }

    private S3Presigner initS3Presigner() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                properties.getAccessKey(),
                properties.getSecretKey()
        );

        return S3Presigner.builder()
                .endpointOverride(URI.create(properties.getEndpoint()))
                .region(Region.of(StrUtil.blankToDefault(properties.getRegion(), "us-east-1")))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }

    private void createBucketIfNotExists() {
        try {
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(properties.getBucketName())
                    .build();
            s3Client.headBucket(headBucketRequest);
        } catch (NoSuchBucketException e) {
            CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                    .bucket(properties.getBucketName())
                    .build();
            s3Client.createBucket(createBucketRequest);

            // 设置公共读权限
            if (properties.getAccessPolicy() == 1) {
                setPublicReadPolicy();
            }
        }
    }

    private void setPublicReadPolicy() {
        String policy = "{" +
                "\"Version\":\"2012-10-17\"," +
                "\"Statement\":[{\"Effect\":\"Allow\"," +
                "\"Principal\":\"*\"," +
                "\"Action\":[\"s3:GetObject\"]," +
                "\"Resource\":[\"arn:aws:s3:::" + properties.getBucketName() + "/*\"]}]}";

        PutBucketPolicyRequest policyRequest = PutBucketPolicyRequest.builder()
                .bucket(properties.getBucketName())
                .policy(policy)
                .build();
        s3Client.putBucketPolicy(policyRequest);
    }

    @Override
    public UploadResult upload(MultipartFile file) {
        try {
            String fileName = generateFileName(file.getOriginalFilename());
            return upload(fileName, file.getInputStream(), file.getContentType());
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public UploadResult upload(String fileName, InputStream inputStream) {
        return upload(fileName, inputStream, "application/octet-stream");
    }

    @Override
    public UploadResult upload(String fileName, InputStream inputStream, String contentType) {
        try {
            String key = getPrefix() + fileName;

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(properties.getBucketName())
                    .key(key)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));

            return UploadResult.builder()
                    .url(getUrl(fileName))
                    .fileName(fileName)
                    .filePath(key)
                    .bucketName(properties.getBucketName())
                    .contentType(contentType)
                    .build();
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(String fileName) {
        try {
            String key = getPrefix() + fileName;
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(properties.getBucketName())
                    .key(key)
                    .build();
            s3Client.deleteObject(deleteObjectRequest);
            return true;
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String getUrl(String fileName) {
        if (StrUtil.isNotBlank(properties.getDomain())) {
            return properties.getDomain() + "/" + getPrefix() + fileName;
        }
        return properties.getEndpoint() + "/" + properties.getBucketName() + "/" + getPrefix() + fileName;
    }

    @Override
    public String getUrl(String fileName, int expire) {
        String key = getPrefix() + fileName;

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(properties.getBucketName())
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(expire))
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    @Override
    public boolean exists(String fileName) {
        try {
            String key = getPrefix() + fileName;
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(properties.getBucketName())
                    .key(key)
                    .build();
            s3Client.headObject(headObjectRequest);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getThumbnailUrl(String fileName, int width, int height) {
        String baseUrl = getUrl(fileName);
        // 添加阿里云OSS图片处理参数
        String processParam = String.format("?x-oss-process=image/resize,w_%d,h_%d,m_lfit", width, height);
        return baseUrl + processParam;
    }

    @Override
    public String getThumbnailUrl(String fileName, String preset) {
        int[] size = resolvePresetSize(preset);
        return getThumbnailUrl(fileName, size[0], size[1]);
    }

    @Override
    public String getImageInfo(String fileName) {
        String baseUrl = getUrl(fileName);
        return baseUrl + "?x-oss-process=image/info";
    }

    private int[] resolvePresetSize(String preset) {
        return switch (preset.toLowerCase()) {
            case "small" -> new int[]{100, 100};
            case "medium" -> new int[]{300, 300};
            case "large" -> new int[]{800, 800};
            default -> new int[]{200, 200};
        };
    }

    private String generateFileName(String originalFileName) {
        String ext = StrUtil.subAfter(originalFileName, ".", true);
        return DateUtil.format(new Date(), "yyyy/MM/dd") + "/" + IdUtil.fastSimpleUUID() + "." + ext;
    }

    private String getPrefix() {
        String prefix = properties.getPrefix();
        if (StrUtil.isBlank(prefix)) {
            return "";
        }
        return prefix.endsWith("/") ? prefix : prefix + "/";
    }

    // ==================== 分片上传相关方法 ====================

    /**
     * 初始化分片上传任务
     *
     * @param fileName    文件名
     * @param fileSize    文件大小
     * @param chunkSize   分片大小
     * @param contentType 内容类型
     * @return 分片上传任务
     */
    public MultipartUploadTask initMultipartUpload(String fileName, long fileSize, int chunkSize, String contentType) {
        try {
            String taskId = IdUtil.fastSimpleUUID();
            String key = getPrefix() + fileName;

            // 创建S3分片上传
            CreateMultipartUploadRequest createRequest = CreateMultipartUploadRequest.builder()
                    .bucket(properties.getBucketName())
                    .key(key)
                    .contentType(contentType)
                    .build();

            CreateMultipartUploadResponse createResponse = s3Client.createMultipartUpload(createRequest);
            String uploadId = createResponse.uploadId();

            // 计算总分片数
            int totalChunks = (int) Math.ceil((double) fileSize / chunkSize);

            // 构建任务对象
            MultipartUploadTask task = MultipartUploadTask.builder()
                    .taskId(taskId)
                    .fileName(fileName)
                    .originalFileName(fileName)
                    .fileSize(fileSize)
                    .contentType(contentType)
                    .chunkSize(chunkSize)
                    .totalChunks(totalChunks)
                    .uploadId(uploadId)
                    .status("INIT")
                    .createTime(java.time.LocalDateTime.now())
                    .updateTime(java.time.LocalDateTime.now())
                    .bucketName(properties.getBucketName())
                    .filePath(key)
                    .uploadedChunks(new java.util.ArrayList<>())
                    .chunkEtags(new java.util.HashMap<>())
                    .build();

            // 存储到Redis（24小时过期）
            com.yunqi.starter.redis.utils.RedisUtils.getInstance().set(
                    "multipart:upload:" + taskId, task, 86400, java.util.concurrent.TimeUnit.SECONDS);

            log.info("初始化分片上传任务: taskId={}, fileName={}, totalChunks={}", taskId, fileName, totalChunks);
            return task;
        } catch (Exception e) {
            log.error("初始化分片上传失败: {}", e.getMessage());
            throw new ServiceException("初始化分片上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传分片
     *
     * @param taskId      任务ID
     * @param chunkIndex  分片索引（从0开始）
     * @param inputStream 分片数据流
     * @return 分片ETag
     */
    public String uploadPart(String taskId, int chunkIndex, InputStream inputStream) {
        try {
            // 从Redis获取任务
            MultipartUploadTask task = getMultipartUploadTask(taskId);
            if (task == null) {
                throw new ServiceException("分片上传任务不存在: " + taskId);
            }

            if (task.isCompleted()) {
                throw new ServiceException("分片上传任务已完成: " + taskId);
            }

            if (task.isAborted()) {
                throw new ServiceException("分片上传任务已取消: " + taskId);
            }

            // 上传分片到S3（partNumber从1开始）
            int partNumber = chunkIndex + 1;
            UploadPartRequest uploadPartRequest = UploadPartRequest.builder()
                    .bucket(task.getBucketName())
                    .key(task.getFilePath())
                    .uploadId(task.getUploadId())
                    .partNumber(partNumber)
                    .build();

            UploadPartResponse response = s3Client.uploadPart(uploadPartRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
            String eTag = response.eTag();

            // 更新任务状态
            task.getUploadedChunks().add(chunkIndex);
            task.getChunkEtags().put(chunkIndex, eTag);
            task.setStatus("UPLOADING");
            task.setUpdateTime(java.time.LocalDateTime.now());

            // 保存回Redis
            com.yunqi.starter.redis.utils.RedisUtils.getInstance().set(
                    "multipart:upload:" + taskId, task, 86400, java.util.concurrent.TimeUnit.SECONDS);

            log.info("上传分片成功: taskId={}, chunkIndex={}/{}", taskId, chunkIndex + 1, task.getTotalChunks());
            return eTag;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("上传分片失败: {}", e.getMessage());
            throw new ServiceException("上传分片失败: " + e.getMessage());
        }
    }

    /**
     * 完成分片上传
     *
     * @param taskId 任务ID
     * @return 上传结果
     */
    public UploadResult completeMultipartUpload(String taskId) {
        try {
            // 从Redis获取任务
            MultipartUploadTask task = getMultipartUploadTask(taskId);
            if (task == null) {
                throw new ServiceException("分片上传任务不存在: " + taskId);
            }

            if (task.isCompleted()) {
                throw new ServiceException("分片上传任务已完成: " + taskId);
            }

            // 检查是否所有分片都已上传
            if (task.getUploadedChunkCount() < task.getTotalChunks()) {
                throw new ServiceException("分片未全部上传完成，当前进度: " + task.getProgress() + "%");
            }

            // 构建已上传分片列表（按partNumber排序）
            java.util.List<CompletedPart> completedParts = new java.util.ArrayList<>();
            for (int i = 0; i < task.getTotalChunks(); i++) {
                String eTag = task.getChunkEtags().get(i);
                if (eTag == null) {
                    throw new ServiceException("分片" + i + "的ETag不存在");
                }
                completedParts.add(CompletedPart.builder()
                        .partNumber(i + 1)
                        .eTag(eTag)
                        .build());
            }

            // 按partNumber排序
            completedParts.sort(java.util.Comparator.comparingInt(CompletedPart::partNumber));

            // 完成分片上传
            CompleteMultipartUploadRequest completeRequest = CompleteMultipartUploadRequest.builder()
                    .bucket(task.getBucketName())
                    .key(task.getFilePath())
                    .uploadId(task.getUploadId())
                    .multipartUpload(CompletedMultipartUpload.builder().parts(completedParts).build())
                    .build();

            s3Client.completeMultipartUpload(completeRequest);

            // 更新任务状态
            task.setStatus("COMPLETED");
            task.setCompleteTime(java.time.LocalDateTime.now());
            task.setUpdateTime(java.time.LocalDateTime.now());

            // 保存回Redis（缩短过期时间，保留一段时间用于查询）
            com.yunqi.starter.redis.utils.RedisUtils.getInstance().set(
                    "multipart:upload:" + taskId, task, 3600, java.util.concurrent.TimeUnit.SECONDS);

            log.info("完成分片上传: taskId={}, fileName={}", taskId, task.getFileName());

            return UploadResult.builder()
                    .url(getUrl(task.getFileName()))
                    .fileName(task.getFileName())
                    .filePath(task.getFilePath())
                    .bucketName(task.getBucketName())
                    .contentType(task.getContentType())
                    .build();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("完成分片上传失败: {}", e.getMessage());
            throw new ServiceException("完成分片上传失败: " + e.getMessage());
        }
    }

    /**
     * 取消分片上传
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    public boolean abortMultipartUpload(String taskId) {
        try {
            // 从Redis获取任务
            MultipartUploadTask task = getMultipartUploadTask(taskId);
            if (task == null) {
                return false;
            }

            if (task.isCompleted()) {
                log.warn("分片上传任务已完成，无法取消: {}", taskId);
                return false;
            }

            // 取消S3分片上传
            AbortMultipartUploadRequest abortRequest = AbortMultipartUploadRequest.builder()
                    .bucket(task.getBucketName())
                    .key(task.getFilePath())
                    .uploadId(task.getUploadId())
                    .build();

            s3Client.abortMultipartUpload(abortRequest);

            // 更新任务状态
            task.setStatus("ABORTED");
            task.setUpdateTime(java.time.LocalDateTime.now());

            // 保存回Redis（缩短过期时间）
            com.yunqi.starter.redis.utils.RedisUtils.getInstance().set(
                    "multipart:upload:" + taskId, task, 3600, java.util.concurrent.TimeUnit.SECONDS);

            log.info("取消分片上传: taskId={}", taskId);
            return true;
        } catch (Exception e) {
            log.error("取消分片上传失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取分片上传任务
     *
     * @param taskId 任务ID
     * @return 分片上传任务
     */
    public MultipartUploadTask getMultipartUploadTask(String taskId) {
        return com.yunqi.starter.redis.utils.RedisUtils.getInstance()
                .get("multipart:upload:" + taskId);
    }

    // ==================== 批量操作相关方法 ====================

    /**
     * 批量上传文件
     *
     * @param files 文件列表
     * @return 上传结果列表
     */
    public java.util.List<UploadResult> batchUpload(java.util.List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        java.util.List<UploadResult> results = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            try {
                UploadResult result = upload(file);
                results.add(result);
            } catch (Exception e) {
                log.error("批量上传文件失败: fileName={}, error={}", file.getOriginalFilename(), e.getMessage());
                // 继续上传其他文件
            }
        }
        return results;
    }

    /**
     * 批量删除文件
     *
     * @param fileNames 文件名列表
     * @return 删除成功的文件名列表
     */
    public java.util.List<String> batchDelete(java.util.List<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        java.util.List<String> deletedFiles = new java.util.ArrayList<>();
        for (String fileName : fileNames) {
            if (delete(fileName)) {
                deletedFiles.add(fileName);
            }
        }
        return deletedFiles;
    }
}
