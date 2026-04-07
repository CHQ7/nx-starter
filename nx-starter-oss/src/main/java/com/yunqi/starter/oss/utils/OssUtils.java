package com.yunqi.starter.oss.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.core.utils.SpringUtils;
import com.yunqi.starter.oss.core.OssClient;
import com.yunqi.starter.oss.entity.UploadResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * OSS工具类
 * <p>
 * 提供文件上传、删除、URL获取等常用操作的封装
 * 以及文件类型校验、文件名安全处理等辅助方法
 *
 * @author nx
 */
@Slf4j
public class OssUtils {

    /**
     * 默认允许的图片类型
     */
    public static final Set<String> DEFAULT_IMAGE_TYPES = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg"
    );

    /**
     * 默认允许的文档类型
     */
    public static final Set<String> DEFAULT_DOCUMENT_TYPES = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );

    /**
     * 默认允许的所有类型
     */
    public static final Set<String> DEFAULT_ALLOWED_TYPES = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
            "zip", "rar", "7z"
    );

    /**
     * 危险文件类型（禁止上传）
     */
    public static final Set<String> DANGEROUS_TYPES = Set.of(
            "exe", "bat", "sh", "cmd", "com", "cpl", "scr", "js",
            "vbs", "vb", "jar", "war", "ear", "class", "jsp", "php", "asp", "aspx"
    );

    /**
     * 获取OSS客户端
     *
     * @return OSS客户端
     */
    public static OssClient getClient() {
        return SpringUtils.getBean(OssClient.class);
    }

    /**
     * 上传文件
     *
     * @param file 文件
     * @return 上传结果
     */
    public static UploadResult upload(MultipartFile file) {
        return getClient().upload(file);
    }

    /**
     * 上传文件（指定文件名）
     *
     * @param fileName    文件名
     * @param inputStream 输入流
     * @return 上传结果
     */
    public static UploadResult upload(String fileName, InputStream inputStream) {
        return getClient().upload(fileName, inputStream);
    }

    /**
     * 上传文件（指定文件名和类型）
     *
     * @param fileName    文件名
     * @param inputStream 输入流
     * @param contentType 文件类型
     * @return 上传结果
     */
    public static UploadResult upload(String fileName, InputStream inputStream, String contentType) {
        return getClient().upload(fileName, inputStream, contentType);
    }

    /**
     * 删除文件
     *
     * @param fileName 文件名
     * @return 是否成功
     */
    public static boolean delete(String fileName) {
        return getClient().delete(fileName);
    }

    /**
     * 获取文件URL
     *
     * @param fileName 文件名
     * @return 文件URL
     */
    public static String getUrl(String fileName) {
        return getClient().getUrl(fileName);
    }

    /**
     * 获取文件URL（带过期时间）
     *
     * @param fileName 文件名
     * @param expire   过期时间（秒）
     * @return 文件URL
     */
    public static String getUrl(String fileName, int expire) {
        return getClient().getUrl(fileName, expire);
    }

    /**
     * 检查文件是否存在
     *
     * @param fileName 文件名
     * @return 是否存在
     */
    public static boolean exists(String fileName) {
        return getClient().exists(fileName);
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 扩展名（小写，不含点）
     */
    public static String getExtension(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "";
        }
        String ext = FileUtil.extName(fileName);
        return ext != null ? ext.toLowerCase() : "";
    }

    /**
     * 校验文件类型
     *
     * @param fileName     文件名
     * @param allowedTypes 允许的类型集合
     * @return 是否合法
     */
    public static boolean isValidType(String fileName, Set<String> allowedTypes) {
        String ext = getExtension(fileName);
        if (StrUtil.isBlank(ext)) {
            return false;
        }
        return allowedTypes.contains(ext.toLowerCase());
    }

    /**
     * 校验文件类型（使用默认允许类型）
     *
     * @param fileName 文件名
     * @return 是否合法
     */
    public static boolean isValidType(String fileName) {
        return isValidType(fileName, DEFAULT_ALLOWED_TYPES);
    }

    /**
     * 校验是否为图片类型
     *
     * @param fileName 文件名
     * @return 是否为图片
     */
    public static boolean isImage(String fileName) {
        return isValidType(fileName, DEFAULT_IMAGE_TYPES);
    }

    /**
     * 校验是否为文档类型
     *
     * @param fileName 文件名
     * @return 是否为文档
     */
    public static boolean isDocument(String fileName) {
        return isValidType(fileName, DEFAULT_DOCUMENT_TYPES);
    }

    /**
     * 校验是否为危险文件类型
     *
     * @param fileName 文件名
     * @return 是否为危险文件
     */
    public static boolean isDangerous(String fileName) {
        String ext = getExtension(fileName);
        if (StrUtil.isBlank(ext)) {
            return false;
        }
        return DANGEROUS_TYPES.contains(ext.toLowerCase());
    }

    /**
     * 校验文件大小
     *
     * @param file        文件
     * @param maxSizeInMb 最大大小（MB）
     * @return 是否在限制内
     */
    public static boolean isValidSize(MultipartFile file, int maxSizeInMb) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        return file.getSize() <= maxSizeInMb * 1024 * 1024L;
    }

    /**
     * 安全处理文件名（防止路径遍历）
     *
     * @param fileName 原始文件名
     * @return 安全的文件名
     */
    public static String sanitizeFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "";
        }
        // 移除路径分隔符
        String sanitized = fileName.replaceAll("[\\\\/]", "");
        // 移除..和.
        sanitized = sanitized.replaceAll("\\.\\.", "");
        // 移除控制字符
        sanitized = sanitized.replaceAll("[\\x00-\\x1f\\x7f]", "");
        return sanitized.trim();
    }

    /**
     * 生成安全的文件名
     *
     * @param originalFileName 原始文件名
     * @return 安全的文件名（保留扩展名）
     */
    public static String generateSafeFileName(String originalFileName) {
        String ext = getExtension(originalFileName);
        String baseName = sanitizeFileName(FileUtil.mainName(originalFileName));
        if (StrUtil.isBlank(baseName)) {
            baseName = "file";
        }
        // 限制长度
        if (baseName.length() > 50) {
            baseName = baseName.substring(0, 50);
        }
        return StrUtil.isBlank(ext) ? baseName : baseName + "." + ext;
    }

    /**
     * 校验并上传文件
     *
     * @param file         文件
     * @param allowedTypes 允许的类型
     * @param maxSizeInMb  最大大小（MB）
     * @return 上传结果
     * @throws ServiceException 校验失败时抛出
     */
    public static UploadResult uploadWithValidation(MultipartFile file, Set<String> allowedTypes, int maxSizeInMb) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        String originalFileName = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFileName)) {
            throw new ServiceException("文件名不能为空");
        }

        // 检查危险文件
        if (isDangerous(originalFileName)) {
            throw new ServiceException("禁止上传该类型文件");
        }

        // 检查文件类型
        if (!isValidType(originalFileName, allowedTypes)) {
            String allowed = String.join(", ", allowedTypes);
            throw new ServiceException("只允许上传以下类型的文件: " + allowed);
        }

        // 检查文件大小
        if (!isValidSize(file, maxSizeInMb)) {
            throw new ServiceException("文件大小不能超过 " + maxSizeInMb + "MB");
        }

        return upload(file);
    }

    /**
     * 校验并上传图片
     *
     * @param file        图片文件
     * @param maxSizeInMb 最大大小（MB）
     * @return 上传结果
     * @throws ServiceException 校验失败时抛出
     */
    public static UploadResult uploadImage(MultipartFile file, int maxSizeInMb) {
        return uploadWithValidation(file, DEFAULT_IMAGE_TYPES, maxSizeInMb);
    }

    /**
     * 校验并上传图片（默认最大5MB）
     *
     * @param file 图片文件
     * @return 上传结果
     * @throws ServiceException 校验失败时抛出
     */
    public static UploadResult uploadImage(MultipartFile file) {
        return uploadImage(file, 5);
    }

    /**
     * 批量删除文件
     *
     * @param fileNames 文件名列表
     * @return 删除成功的数量
     */
    public static int batchDelete(List<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            return 0;
        }
        int successCount = 0;
        for (String fileName : fileNames) {
            if (delete(fileName)) {
                successCount++;
            }
        }
        return successCount;
    }

    /**
     * 批量删除文件
     *
     * @param fileNames 文件名数组
     * @return 删除成功的数量
     */
    public static int batchDelete(String... fileNames) {
        return batchDelete(Arrays.asList(fileNames));
    }

    /**
     * 获取文件内容类型
     *
     * @param fileName 文件名
     * @return Content-Type
     */
    public static String getContentType(String fileName) {
        String ext = getExtension(fileName);
        return switch (ext) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            case "svg" -> "image/svg+xml";
            case "pdf" -> "application/pdf";
            case "doc" -> "application/msword";
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls" -> "application/vnd.ms-excel";
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt" -> "application/vnd.ms-powerpoint";
            case "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt" -> "text/plain";
            case "zip" -> "application/zip";
            case "json" -> "application/json";
            default -> "application/octet-stream";
        };
    }

    /**
     * 从URL中提取文件名
     *
     * @param url URL
     * @return 文件名
     */
    public static String extractFileNameFromUrl(String url) {
        if (StrUtil.isBlank(url)) {
            return "";
        }
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash == -1) {
            return url;
        }
        // 处理查询参数
        String fileName = url.substring(lastSlash + 1);
        int queryIndex = fileName.indexOf('?');
        if (queryIndex > 0) {
            fileName = fileName.substring(0, queryIndex);
        }
        return sanitizeFileName(fileName);
    }
}
