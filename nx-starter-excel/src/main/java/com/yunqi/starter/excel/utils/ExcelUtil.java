package com.yunqi.starter.excel.utils;

import cn.idev.excel.EasyExcel;
import cn.idev.excel.ExcelWriter;
import cn.idev.excel.write.builder.ExcelWriterBuilder;
import cn.idev.excel.write.metadata.WriteSheet;
import cn.idev.excel.write.metadata.fill.FillConfig;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.excel.core.DefaultExcelListener;
import com.yunqi.starter.excel.core.ExcelResult;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Excel工具类
 *
 * @author nx
 */
@Slf4j
public class ExcelUtil {

    /**
     * 导出Excel到响应流
     *
     * @param response 响应对象
     * @param filename 文件名（不带后缀）
     * @param sheetName Sheet名称
     * @param clazz    数据类型
     * @param data     数据列表
     */
    public static <T> void export(HttpServletResponse response, String filename, String sheetName,
                                  Class<T> clazz, List<T> data) {
        try {
            setResponseHeader(response, filename);
            EasyExcel.write(response.getOutputStream(), clazz)
                    .sheet(sheetName)
                    .doWrite(data);
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage());
            throw new ServiceException("Excel导出失败");
        }
    }

    /**
     * 导出Excel到响应流（多Sheet）
     *
     * @param response 响应对象
     * @param filename 文件名
     * @param sheets   Sheet配置
     */
    public static void exportMultiSheet(HttpServletResponse response, String filename,
                                        List<SheetConfig<?>> sheets) {
        try {
            setResponseHeader(response, filename);
            ExcelWriter writer = EasyExcel.write(response.getOutputStream()).build();

            for (int i = 0; i < sheets.size(); i++) {
                SheetConfig<?> sheet = sheets.get(i);
                WriteSheet writeSheet = EasyExcel.writerSheet(i, sheet.getSheetName())
                        .head(sheet.getClazz())
                        .build();
                writer.write(sheet.getData(), writeSheet);
            }
            writer.finish();
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage());
            throw new ServiceException("Excel导出失败");
        }
    }

    /**
     * 导入Excel
     *
     * @param inputStream 输入流
     * @param clazz       数据类型
     * @return 导入结果
     */
    public static <T> ExcelResult<T> importExcel(InputStream inputStream, Class<T> clazz) {
        DefaultExcelListener<T> listener = new DefaultExcelListener<>();
        EasyExcel.read(inputStream, clazz, listener).sheet().doRead();
        return listener.getResult();
    }

    /**
     * 导入Excel（带批量处理）
     *
     * @param inputStream   输入流
     * @param clazz         数据类型
     * @param batchConsumer 批量处理器
     * @return 导入结果
     */
    public static <T> ExcelResult<T> importExcel(InputStream inputStream, Class<T> clazz,
                                                  Consumer<List<T>> batchConsumer) {
        DefaultExcelListener<T> listener = new DefaultExcelListener<>(batchConsumer);
        EasyExcel.read(inputStream, clazz, listener).sheet().doRead();
        return listener.getResult();
    }

    /**
     * 导入Excel（指定Sheet）
     *
     * @param inputStream 输入流
     * @param clazz       数据类型
     * @param sheetNo     Sheet编号（从0开始）
     * @return 导入结果
     */
    public static <T> ExcelResult<T> importExcel(InputStream inputStream, Class<T> clazz, int sheetNo) {
        DefaultExcelListener<T> listener = new DefaultExcelListener<>();
        EasyExcel.read(inputStream, clazz, listener).sheet(sheetNo).doRead();
        return listener.getResult();
    }

    /**
     * 写入Excel到输出流
     *
     * @param outputStream 输出流
     * @param clazz        数据类型
     * @param data         数据列表
     */
    public static <T> void write(OutputStream outputStream, Class<T> clazz, List<T> data) {
        EasyExcel.write(outputStream, clazz).sheet("Sheet1").doWrite(data);
    }

    /**
     * 设置响应头
     */
    private static void setResponseHeader(HttpServletResponse response, String filename) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFilename + ".xlsx");
    }

    // ==================== 模板导出方法 ====================

    /**
     * 基于模板导出（单条数据填充）
     *
     * @param templateInputStream 模板输入流
     * @param data                填充数据
     * @param response            响应对象
     * @param filename            导出文件名
     */
    public static <T> void exportTemplate(InputStream templateInputStream, T data,
                                          HttpServletResponse response, String filename) {
        exportTemplate(templateInputStream, data, response, filename, null);
    }

    /**
     * 基于模板导出（单条数据填充，指定Sheet）
     *
     * @param templateInputStream 模板输入流
     * @param data                填充数据
     * @param response            响应对象
     * @param filename            导出文件名
     * @param sheetNo             Sheet编号（从0开始，null表示第一个）
     */
    public static <T> void exportTemplate(InputStream templateInputStream, T data,
                                          HttpServletResponse response, String filename, Integer sheetNo) {
        try {
            setResponseHeader(response, filename);
            ExcelWriter writer = EasyExcel.write(response.getOutputStream())
                    .withTemplate(templateInputStream)
                    .build();

            // 将对象转为 Map 填充
            Map<String, Object> map = beanToMap(data);

            WriteSheet writeSheet = sheetNo != null
                    ? EasyExcel.writerSheet(sheetNo).build()
                    : EasyExcel.writerSheet().build();

            writer.fill(map, writeSheet);
            writer.finish();
        } catch (IOException e) {
            log.error("Excel模板导出失败: {}", e.getMessage());
            throw new ServiceException("Excel模板导出失败");
        }
    }

    /**
     * 基于模板导出（列表数据填充）
     *
     * @param templateInputStream 模板输入流
     * @param list                列表数据
     * @param response            响应对象
     * @param filename            导出文件名
     */
    public static <T> void exportTemplateList(InputStream templateInputStream, List<T> list,
                                              HttpServletResponse response, String filename) {
        exportTemplateList(templateInputStream, list, response, filename, null);
    }

    /**
     * 基于模板导出（列表数据填充）
     *
     * @param templateInputStream 模板输入流
     * @param list                列表数据
     * @param response            响应对象
     * @param filename            导出文件名
     * @param sheetNo             Sheet编号
     */
    public static <T> void exportTemplateList(InputStream templateInputStream, List<T> list,
                                              HttpServletResponse response, String filename,
                                              Integer sheetNo) {
        try {
            setResponseHeader(response, filename);
            ExcelWriter writer = EasyExcel.write(response.getOutputStream())
                    .withTemplate(templateInputStream)
                    .build();

            WriteSheet writeSheet = sheetNo != null
                    ? EasyExcel.writerSheet(sheetNo).build()
                    : EasyExcel.writerSheet().build();

            // 设置填充配置
            FillConfig fillConfig = FillConfig.builder()
                    .forceNewRow(Boolean.FALSE)
                    .build();

            writer.fill(list, fillConfig, writeSheet);
            writer.finish();
        } catch (IOException e) {
            log.error("Excel模板导出失败: {}", e.getMessage());
            throw new ServiceException("Excel模板导出失败");
        }
    }

    /**
     * 基于模板导出（Map数据填充）
     *
     * @param templateInputStream 模板输入流
     * @param dataMap             填充数据（key对应模板中的{key}）
     * @param response            响应对象
     * @param filename            导出文件名
     */
    public static void exportTemplateMap(InputStream templateInputStream, Map<String, Object> dataMap,
                                         HttpServletResponse response, String filename) {
        exportTemplateMap(templateInputStream, dataMap, null, response, filename, null);
    }

    /**
     * 基于模板导出（组合填充：Map + 列表）
     *
     * @param templateInputStream 模板输入流
     * @param dataMap             单条数据（填充{key}）
     * @param list                列表数据（填充{.key}）
     * @param response            响应对象
     * @param filename            导出文件名
     * @param sheetNo             Sheet编号
     */
    public static <T> void exportTemplateMap(InputStream templateInputStream, Map<String, Object> dataMap,
                                             List<T> list, HttpServletResponse response, String filename, Integer sheetNo) {
        try {
            setResponseHeader(response, filename);
            ExcelWriter writer = EasyExcel.write(response.getOutputStream())
                    .withTemplate(templateInputStream)
                    .build();

            WriteSheet writeSheet = sheetNo != null
                    ? EasyExcel.writerSheet(sheetNo).build()
                    : EasyExcel.writerSheet().build();

            // 先填充单条数据
            if (dataMap != null && !dataMap.isEmpty()) {
                writer.fill(dataMap, writeSheet);
            }

            // 再填充列表数据
            if (list != null && !list.isEmpty()) {
                writer.fill(list, writeSheet);
            }

            writer.finish();
        } catch (IOException e) {
            log.error("Excel模板导出失败: {}", e.getMessage());
            throw new ServiceException("Excel模板导出失败");
        }
    }

    /**
     * 写入模板到输出流（文件操作）
     *
     * @param templateInputStream 模板输入流
     * @param dataMap             填充数据
     * @param outputStream        输出流
     */
    public static void fillTemplate(InputStream templateInputStream, Map<String, Object> dataMap,
                                    OutputStream outputStream) {
        ExcelWriter writer = EasyExcel.write(outputStream)
                .withTemplate(templateInputStream)
                .build();
        writer.fill(dataMap, EasyExcel.writerSheet().build());
        writer.finish();
    }

    /**
     * Bean 转为 Map
     */
    private static Map<String, Object> beanToMap(Object bean) {
        Map<String, Object> map = new HashMap<>();
        if (bean == null) {
            return map;
        }
        if (bean instanceof Map) {
            return (Map<String, Object>) bean;
        }

        // 使用反射获取字段值
        java.lang.reflect.Field[] fields = bean.getClass().getDeclaredFields();
        for (java.lang.reflect.Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(bean);
                map.put(field.getName(), value);
            } catch (IllegalAccessException e) {
                log.warn("获取字段值失败: {}", field.getName());
            }
        }
        return map;
    }

    // ==================== Sheet配置类 ====================
    public static class SheetConfig<T> {
        private final String sheetName;
        private final Class<T> clazz;
        private final List<T> data;

        public SheetConfig(String sheetName, Class<T> clazz, List<T> data) {
            this.sheetName = sheetName;
            this.clazz = clazz;
            this.data = data;
        }

        public String getSheetName() {
            return sheetName;
        }

        public Class<T> getClazz() {
            return clazz;
        }

        public List<T> getData() {
            return data;
        }
    }
}
