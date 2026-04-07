package com.yunqi.starter.oss.core;

import com.yunqi.starter.oss.entity.MultipartUploadTask;
import com.yunqi.starter.oss.entity.UploadResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

/**
 * OSS客户端接口
 *
 * @author nx
 */
public interface OssClient {

    /**
     * 上传文件
     *
     * @param file 文件
     * @return 上传结果
     */
    UploadResult upload(MultipartFile file);

    /**
     * 上传文件
     *
     * @param fileName 文件名
     * @param inputStream 输入流
     * @return 上传结果
     */
    UploadResult upload(String fileName, InputStream inputStream);

    /**
     * 上传文件
     *
     * @param fileName 文件名
     * @param inputStream 输入流
     * @param contentType 文件类型
     * @return 上传结果
     */
    UploadResult upload(String fileName, InputStream inputStream, String contentType);

    /**
     * 删除文件
     *
     * @param fileName 文件名
     * @return 是否成功
     */
    boolean delete(String fileName);

    /**
     * 获取文件URL
     *
     * @param fileName 文件名
     * @return 文件URL
     */
    String getUrl(String fileName);

    /**
     * 获取文件URL（带过期时间）
     *
     * @param fileName 文件名
     * @param expire 过期时间（秒）
     * @return 文件URL
     */
    String getUrl(String fileName, int expire);

    /**
     * 检查文件是否存在
     *
     * @param fileName 文件名
     * @return 是否存在
     */
    boolean exists(String fileName);

    /**
     * 获取缩略图URL
     *
     * @param fileName 文件名
     * @param width    缩略图宽度
     * @param height   缩略图高度
     * @return 缩略图URL
     */
    String getThumbnailUrl(String fileName, int width, int height);

    /**
     * 获取缩略图URL（使用预设尺寸）
     *
     * @param fileName 文件名
     * @param preset   预设名称（如 small, medium, large）
     * @return 缩略图URL
     */
    String getThumbnailUrl(String fileName, String preset);

    /**
     * 获取图片信息
     *
     * @param fileName 文件名
     * @return 图片信息JSON字符串
     */
    String getImageInfo(String fileName);

    // ==================== 分片上传 ====================

    /**
     * 初始化分片上传任务
     *
     * @param fileName    文件名
     * @param fileSize    文件大小
     * @param chunkSize   分片大小
     * @param contentType 文件类型
     * @return 分片上传任务
     */
    MultipartUploadTask initMultipartUpload(String fileName, long fileSize, int chunkSize, String contentType);

    /**
     * 上传分片
     *
     * @param taskId      任务ID
     * @param chunkIndex  分片索引（从0开始）
     * @param inputStream 分片数据流
     * @return 分片ETag
     */
    String uploadPart(String taskId, int chunkIndex, InputStream inputStream);

    /**
     * 完成分片上传
     *
     * @param taskId 任务ID
     * @return 上传结果
     */
    UploadResult completeMultipartUpload(String taskId);

    /**
     * 取消分片上传
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean abortMultipartUpload(String taskId);

    /**
     * 获取分片上传任务
     *
     * @param taskId 任务ID
     * @return 分片上传任务
     */
    MultipartUploadTask getMultipartUploadTask(String taskId);

    // ==================== 批量操作 ====================

    /**
     * 批量上传文件
     *
     * @param files 文件列表
     * @return 上传结果列表
     */
    List<UploadResult> batchUpload(List<MultipartFile> files);

    /**
     * 批量删除文件
     *
     * @param fileNames 文件名列表
     * @return 删除成功的文件名列表
     */
    List<String> batchDelete(List<String> fileNames);
}
