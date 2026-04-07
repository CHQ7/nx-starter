package com.yunqi.starter.excel.convert;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;
import com.yunqi.starter.excel.annotation.Excel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;

/**
 * Excel 日期时间转换器
 * <p>
 * 支持多种日期格式和类型（LocalDateTime、LocalDate、Date）
 *
 * @author nx
 */
public class DateTimeConverter implements Converter<Object> {

    /**
     * 默认日期时间格式
     */
    public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 默认日期格式
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";

    @Override
    public Object convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        if (cellData.getData() == null) {
            return null;
        }

        // 获取目标类型和日期格式
        Class<?> fieldType = contentProperty != null && contentProperty.getField() != null
                ? contentProperty.getField().getType()
                : null;
        String dateFormat = getDateFormat(contentProperty);

        // 数值类型（Excel 内部日期存储为数字）
        if (cellData.getData() instanceof Number) {
            // Excel 日期是从 1900-01-01 开始的天数
            return convertFromExcelDate(((Number) cellData.getData()).doubleValue(), fieldType);
        }

        // 字符串类型
        String dateStr = cellData.getStringValue();
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }

        return parseDateString(dateStr, dateFormat, fieldType);
    }

    @Override
    public WriteCellData<?> convertToExcelData(Object value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>();
        }

        String dateFormat = getDateFormat(contentProperty);

        // LocalDateTime
        if (value instanceof LocalDateTime) {
            return new WriteCellData<>(((LocalDateTime) value).format(DateTimeFormatter.ofPattern(dateFormat)));
        }

        // LocalDate
        if (value instanceof LocalDate) {
            return new WriteCellData<>(((LocalDate) value).format(DateTimeFormatter.ofPattern(dateFormat)));
        }

        // java.util.Date
        if (value instanceof Date) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
            LocalDateTime localDateTime = new java.sql.Timestamp(((Date) value).getTime()).toLocalDateTime();
            return new WriteCellData<>(localDateTime.format(formatter));
        }

        // 字符串直接返回
        if (value instanceof String) {
            return new WriteCellData<>((String) value);
        }

        return new WriteCellData<>(value.toString());
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return Object.class;
    }

    /**
     * 从 Excel 日期数值转换
     */
    private Object convertFromExcelDate(double excelDate, Class<?> targetType) {
        // Excel 日期基准：1900-01-01（实际上是 1900-01-00，Excel 有 bug）
        // 计算天数对应的日期
        long days = (long) excelDate;
        int millisecondsInDay = (int) ((excelDate - days) * 24 * 60 * 60 * 1000);

        // Excel 1900 年被错误地认为是闰年，需要调整
        if (days > 59) {
            days -= 1;
        }

        java.util.Calendar calendar = new java.util.GregorianCalendar(1900, 0, 1);
        calendar.add(java.util.Calendar.DATE, (int) days - 1);
        calendar.add(java.util.Calendar.MILLISECOND, millisecondsInDay);

        Date date = calendar.getTime();

        // 根据目标类型转换
        if (targetType == LocalDateTime.class) {
            return new java.sql.Timestamp(date.getTime()).toLocalDateTime();
        } else if (targetType == LocalDate.class) {
            return new java.sql.Date(date.getTime()).toLocalDate();
        } else {
            return date;
        }
    }

    /**
     * 解析日期字符串
     */
    private Object parseDateString(String dateStr, String format, Class<?> targetType) {
        // 尝试多种格式
        String[] patterns = {format, DEFAULT_DATE_TIME_FORMAT, DEFAULT_DATE_FORMAT,
                "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd", "yyyy年MM月dd日"};

        for (String pattern : patterns) {
            if (pattern == null) continue;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

                if (targetType == LocalDateTime.class) {
                    return LocalDateTime.parse(dateStr, formatter);
                } else if (targetType == LocalDate.class) {
                    return LocalDate.parse(dateStr, formatter);
                } else {
                    // 默认转为 Date
                    LocalDateTime localDateTime = LocalDateTime.parse(dateStr, formatter);
                    return java.sql.Timestamp.valueOf(localDateTime);
                }
            } catch (Exception e) {
                // 尝试下一个格式
            }
        }

        // 都失败了，返回原字符串
        return dateStr;
    }

    /**
     * 从注解中获取日期格式
     */
    private String getDateFormat(ExcelContentProperty contentProperty) {
        if (contentProperty == null || contentProperty.getField() == null) {
            return DEFAULT_DATE_TIME_FORMAT;
        }
        Excel excelAnnotation = contentProperty.getField().getAnnotation(Excel.class);
        if (excelAnnotation != null && !excelAnnotation.dateFormat().isEmpty()) {
            return excelAnnotation.dateFormat();
        }
        return DEFAULT_DATE_TIME_FORMAT;
    }
}
