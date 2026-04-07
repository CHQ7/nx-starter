package com.yunqi.starter.oss.validator;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileReader;
import cn.hutool.core.util.StrUtil;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.oss.utils.OssUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 文件校验器
 * <p>
 * 提供文件类型、大小、魔数等校验功能
 * 防止路径遍历、文件类型伪装等安全问题
 *
 * @author nx
 */
@Slf4j
public class FileValidator {

    /**
     * 默认最大文件大小（10MB）
     */
    public static final int DEFAULT_MAX_SIZE_MB = 10;

    /**
     * 最大文件名长度
     */
    public static final int MAX_FILE_NAME_LENGTH = 255;

    /**
     * 文件魔数映射表（用于校验真实文件类型）
     */
    private static final Map<String, byte[]> FILE_MAGIC_NUMBERS = new HashMap<>();

    static {
        // 图片格式
        FILE_MAGIC_NUMBERS.put("jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        FILE_MAGIC_NUMBERS.put("jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        FILE_MAGIC_NUMBERS.put("png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
        FILE_MAGIC_NUMBERS.put("gif", new byte[]{0x47, 0x49, 0x46, 0x38});
        FILE_MAGIC_NUMBERS.put("bmp", new byte[]{0x42, 0x4D});
        FILE_MAGIC_NUMBERS.put("webp", new byte[]{0x52, 0x49, 0x46, 0x46});

        // 文档格式
        FILE_MAGIC_NUMBERS.put("pdf", new byte[]{(byte) 0x25, 0x50, 0x44, 0x46});

        // ZIP格式（docx, xlsx, pptx 都是基于ZIP的）
        FILE_MAGIC_NUMBERS.put("zip", new byte[]{0x50, 0x4B, 0x03, 0x04});
        FILE_MAGIC_NUMBERS.put("docx", new byte[]{0x50, 0x4B, 0x03, 0x04});
        FILE_MAGIC_NUMBERS.put("xlsx", new byte[]{0x50, 0x4B, 0x03, 0x04});
        FILE_MAGIC_NUMBERS.put("pptx", new byte[]{0x50, 0x4B, 0x03, 0x04});

        // Office老格式
        FILE_MAGIC_NUMBERS.put("doc", new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0});
        FILE_MAGIC_NUMBERS.put("xls", new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0});
        FILE_MAGIC_NUMBERS.put("ppt", new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0});
    }

    /**
     * 校验结果
     */
    @Data
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }
    }

    /**
     * 校验文件（完整校验）
     *
     * @param file         文件
     * @param allowedTypes 允许的类型
     * @param maxSizeInMb  最大大小（MB）
     * @return 校验结果
     */
    public static ValidationResult validate(MultipartFile file, Set<String> allowedTypes, int maxSizeInMb) {
        // 基础校验
        ValidationResult basicResult = validateBasic(file);
        if (!basicResult.isValid()) {
            return basicResult;
        }

        // 文件名安全校验
        ValidationResult nameResult = validateFileName(file.getOriginalFilename());
        if (!nameResult.isValid()) {
            return nameResult;
        }

        // 文件类型校验
        ValidationResult typeResult = validateFileType(file.getOriginalFilename(), allowedTypes);
        if (!typeResult.isValid()) {
            return typeResult;
        }

        // 文件大小校验
        ValidationResult sizeResult = validateFileSize(file, maxSizeInMb);
        if (!sizeResult.isValid()) {
            return sizeResult;
        }

        // 危险文件校验
        ValidationResult dangerousResult = validateDangerous(file.getOriginalFilename());
        if (!dangerousResult.isValid()) {
            return dangerousResult;
        }

        // 魔数校验
        try {
            ValidationResult magicResult = validateMagicNumber(file);
            if (!magicResult.isValid()) {
                return magicResult;
            }
        } catch (IOException e) {
            log.warn("魔数校验失败: {}", e.getMessage());
            // 魔数校验失败不阻止上传，记录警告即可
        }

        return ValidationResult.success();
    }

    /**
     * 校验文件（使用默认配置）
     *
     * @param file 文件
     * @return 校验结果
     */
    public static ValidationResult validate(MultipartFile file) {
        return validate(file, OssUtils.DEFAULT_ALLOWED_TYPES, DEFAULT_MAX_SIZE_MB);
    }

    /**
     * 基础校验
     *
     * @param file 文件
     * @return 校验结果
     */
    public static ValidationResult validateBasic(MultipartFile file) {
        if (file == null) {
            return ValidationResult.fail("上传文件不能为空");
        }
        if (file.isEmpty()) {
            return ValidationResult.fail("上传文件内容为空");
        }
        if (StrUtil.isBlank(file.getOriginalFilename())) {
            return ValidationResult.fail("文件名不能为空");
        }
        return ValidationResult.success();
    }

    /**
     * 校验文件名
     *
     * @param fileName 文件名
     * @return 校验结果
     */
    public static ValidationResult validateFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return ValidationResult.fail("文件名不能为空");
        }

        // 检查文件名长度
        if (fileName.length() > MAX_FILE_NAME_LENGTH) {
            return ValidationResult.fail("文件名过长，不能超过 " + MAX_FILE_NAME_LENGTH + " 个字符");
        }

        // 检查路径遍历字符
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return ValidationResult.fail("文件名包含非法字符");
        }

        // 检查控制字符
        if (fileName.matches(".*[\\x00-\\x1f\\x7f].*")) {
            return ValidationResult.fail("文件名包含非法字符");
        }

        return ValidationResult.success();
    }

    /**
     * 校验文件类型
     *
     * @param fileName     文件名
     * @param allowedTypes 允许的类型
     * @return 校验结果
     */
    public static ValidationResult validateFileType(String fileName, Set<String> allowedTypes) {
        String ext = OssUtils.getExtension(fileName);
        if (StrUtil.isBlank(ext)) {
            return ValidationResult.fail("无法识别文件类型");
        }

        if (!allowedTypes.contains(ext.toLowerCase())) {
            return ValidationResult.fail("不支持的文件类型: " + ext);
        }

        return ValidationResult.success();
    }

    /**
     * 校验文件大小
     *
     * @param file        文件
     * @param maxSizeInMb 最大大小（MB）
     * @return 校验结果
     */
    public static ValidationResult validateFileSize(MultipartFile file, int maxSizeInMb) {
        if (maxSizeInMb <= 0) {
            return ValidationResult.success();
        }

        long maxSize = maxSizeInMb * 1024 * 1024L;
        if (file.getSize() > maxSize) {
            return ValidationResult.fail(
                    String.format("文件大小超过限制（最大 %dMB，当前 %.2fMB）",
                            maxSizeInMb, file.getSize() / (1024.0 * 1024.0)));
        }

        return ValidationResult.success();
    }

    /**
     * 校验危险文件类型
     *
     * @param fileName 文件名
     * @return 校验结果
     */
    public static ValidationResult validateDangerous(String fileName) {
        if (OssUtils.isDangerous(fileName)) {
            return ValidationResult.fail("禁止上传该类型文件");
        }
        return ValidationResult.success();
    }

    /**
     * 魔数校验（检查文件真实类型是否与扩展名一致）
     *
     * @param file 文件
     * @return 校验结果
     * @throws IOException IO异常
     */
    public static ValidationResult validateMagicNumber(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return ValidationResult.success();
        }

        String ext = OssUtils.getExtension(file.getOriginalFilename());
        if (StrUtil.isBlank(ext)) {
            return ValidationResult.success();
        }

        byte[] expectedMagic = FILE_MAGIC_NUMBERS.get(ext.toLowerCase());
        if (expectedMagic == null) {
            // 没有该类型的魔数定义，跳过校验
            return ValidationResult.success();
        }

        try (InputStream is = file.getInputStream()) {
            byte[] actualMagic = new byte[expectedMagic.length];
            int read = is.read(actualMagic);

            if (read < expectedMagic.length) {
                return ValidationResult.fail("文件内容不完整");
            }

            if (!Arrays.equals(expectedMagic, actualMagic)) {
                log.warn("文件魔数不匹配，扩展名: {}，可能是伪装文件", ext);
                return ValidationResult.fail("文件类型与扩展名不匹配");
            }
        }

        return ValidationResult.success();
    }

    /**
     * 获取文件真实类型（基于魔数）
     *
     * @param file 文件
     * @return 真实类型（基于魔数），如果无法识别则返回扩展名
     * @throws IOException IO异常
     */
    public static String getRealType(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return "";
        }

        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[8];
            int read = is.read(header);

            if (read < 2) {
                return OssUtils.getExtension(file.getOriginalFilename());
            }

            // 检查各个魔数
            for (Map.Entry<String, byte[]> entry : FILE_MAGIC_NUMBERS.entrySet()) {
                byte[] magic = entry.getValue();
                if (read >= magic.length && Arrays.equals(Arrays.copyOf(header, magic.length), magic)) {
                    return entry.getKey();
                }
            }
        }

        return OssUtils.getExtension(file.getOriginalFilename());
    }

    /**
     * 校验并抛出异常
     *
     * @param file         文件
     * @param allowedTypes 允许的类型
     * @param maxSizeInMb  最大大小（MB）
     * @throws ServiceException 校验失败时抛出
     */
    public static void validateAndThrow(MultipartFile file, Set<String> allowedTypes, int maxSizeInMb) {
        ValidationResult result = validate(file, allowedTypes, maxSizeInMb);
        if (!result.isValid()) {
            throw new ServiceException(result.getMessage());
        }
    }

    /**
     * 校验并抛出异常（使用默认配置）
     *
     * @param file 文件
     * @throws ServiceException 校验失败时抛出
     */
    public static void validateAndThrow(MultipartFile file) {
        validateAndThrow(file, OssUtils.DEFAULT_ALLOWED_TYPES, DEFAULT_MAX_SIZE_MB);
    }

    /**
     * 校验图片文件
     *
     * @param file        文件
     * @param maxSizeInMb 最大大小（MB）
     * @return 校验结果
     */
    public static ValidationResult validateImage(MultipartFile file, int maxSizeInMb) {
        return validate(file, OssUtils.DEFAULT_IMAGE_TYPES, maxSizeInMb);
    }

    /**
     * 校验图片文件（默认5MB）
     *
     * @param file 文件
     * @return 校验结果
     */
    public static ValidationResult validateImage(MultipartFile file) {
        return validateImage(file, 5);
    }

    /**
     * 校验文档文件
     *
     * @param file        文件
     * @param maxSizeInMb 最大大小（MB）
     * @return 校验结果
     */
    public static ValidationResult validateDocument(MultipartFile file, int maxSizeInMb) {
        return validate(file, OssUtils.DEFAULT_DOCUMENT_TYPES, maxSizeInMb);
    }

    /**
     * 校验文档文件（默认10MB）
     *
     * @param file 文件
     * @return 校验结果
     */
    public static ValidationResult validateDocument(MultipartFile file) {
        return validateDocument(file, DEFAULT_MAX_SIZE_MB);
    }
}
