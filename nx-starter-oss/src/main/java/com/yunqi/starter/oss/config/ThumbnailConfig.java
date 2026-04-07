package com.yunqi.starter.oss.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * 缩略图配置
 * <p>
 * 配置缩略图生成规则，支持多种尺寸预设
 *
 * @author nx
 */
@Data
@ConfigurationProperties(prefix = "oss.thumbnail")
public class ThumbnailConfig {

    /**
     * 是否启用缩略图
     */
    private boolean enabled = true;

    /**
     * 默认缩略图宽度
     */
    private int defaultWidth = 200;

    /**
     * 默认缩略图高度
     */
    private int defaultHeight = 200;

    /**
     * 缩略图质量（1-100）
     */
    private int quality = 80;

    /**
     * 是否保持宽高比
     */
    private boolean keepRatio = true;

    /**
     * 缩放模式：fit（适应）、fill（填充）、crop（裁剪）
     */
    private String mode = "fit";

    /**
     * 自定义尺寸预设
     * key: 预设名称（如 small, medium, large）
     * value: 尺寸（如 100x100, 300x300, 800x800）
     */
    private Map<String, String> presets = new HashMap<>();

    public ThumbnailConfig() {
        // 默认预设
        presets.put("small", "100x100");
        presets.put("medium", "300x300");
        presets.put("large", "800x800");
    }

    /**
     * 解析预设尺寸
     *
     * @param preset 预设名称
     * @return 尺寸数组 [width, height]，如果不存在返回默认尺寸
     */
    public int[] resolvePreset(String preset) {
        String size = presets.get(preset);
        if (size == null) {
            return new int[]{defaultWidth, defaultHeight};
        }

        String[] parts = size.split("x");
        if (parts.length != 2) {
            return new int[]{defaultWidth, defaultHeight};
        }

        try {
            int width = Integer.parseInt(parts[0]);
            int height = Integer.parseInt(parts[1]);
            return new int[]{width, height};
        } catch (NumberFormatException e) {
            return new int[]{defaultWidth, defaultHeight};
        }
    }

    /**
     * 获取图片处理参数（用于OSS图片处理URL）
     *
     * @param width  宽度
     * @param height 高度
     * @return 图片处理参数字符串
     */
    public String getProcessParam(int width, int height) {
        return switch (mode) {
            case "fill" -> String.format("image/resize,w_%d,h_%d,m_fill", width, height);
            case "crop" -> String.format("image/crop,w_%d,h_%d", width, height);
            default -> String.format("image/resize,w_%d,h_%d,m_lfit", width, height);
        };
    }

    /**
     * 获取带质量的图片处理参数
     *
     * @param width  宽度
     * @param height 高度
     * @return 图片处理参数字符串
     */
    public String getProcessParamWithQuality(int width, int height) {
        String baseParam = getProcessParam(width, height);
        if (quality > 0 && quality < 100) {
            return baseParam + ",q_" + quality;
        }
        return baseParam;
    }
}
