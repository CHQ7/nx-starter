package com.yunqi.starter.excel.convert;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;
import com.yunqi.starter.excel.annotation.Excel;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/**
 * Excel 字典类型转换器
 * <p>
 * 导出时将字典值转换为标签
 * 导入时将标签转换为字典值
 * <p>
 * 使用方式：
 * 1. 注册字典查询函数：DictConverter.registerDictFunction(dictType, function)
 * 2. 在实体类字段上添加注解：@Excel(name = "性别", dictType = "sys_user_sex")
 *
 * @author nx
 */
public class DictConverter implements Converter<String> {

    /**
     * 字典查询函数缓存
     * key: dictType, value: (dictValue) -> dictLabel 或 (dictLabel) -> dictValue
     */
    private static final Map<String, BiFunction<String, Boolean, String>> DICT_FUNCTIONS = new ConcurrentHashMap<>();

    /**
     * 注册字典查询函数
     *
     * @param dictType 字典类型
     * @param function 查询函数，参数：(key, isLabelToValue)，返回：转换后的值
     *                 isLabelToValue=true: 标签转值（导入）
     *                 isLabelToValue=false: 值转标签（导出）
     */
    public static void registerDictFunction(String dictType, BiFunction<String, Boolean, String> function) {
        DICT_FUNCTIONS.put(dictType, function);
    }

    /**
     * 移除字典查询函数
     */
    public static void removeDictFunction(String dictType) {
        DICT_FUNCTIONS.remove(dictType);
    }

    /**
     * 清除所有字典函数
     */
    public static void clearDictFunctions() {
        DICT_FUNCTIONS.clear();
    }

    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        String dictType = getDictType(contentProperty);
        if (dictType == null || dictType.isEmpty()) {
            return cellData.getStringValue();
        }

        String label = cellData.getStringValue();
        if (label == null || label.isEmpty()) {
            return null;
        }

        // 标签转值（导入）
        BiFunction<String, Boolean, String> function = DICT_FUNCTIONS.get(dictType);
        if (function != null) {
            return function.apply(label, true);
        }

        return label;
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        String dictType = getDictType(contentProperty);
        if (dictType == null || dictType.isEmpty() || value == null || value.isEmpty()) {
            return new WriteCellData<>(value);
        }

        // 值转标签（导出）
        BiFunction<String, Boolean, String> function = DICT_FUNCTIONS.get(dictType);
        if (function != null) {
            String label = function.apply(value, false);
            return new WriteCellData<>(label != null ? label : value);
        }

        return new WriteCellData<>(value);
    }

    /**
     * 从注解中获取字典类型
     */
    private String getDictType(ExcelContentProperty contentProperty) {
        if (contentProperty == null) {
            return null;
        }

        Field field = contentProperty.getField();
        if (field == null) {
            return null;
        }

        Excel excelAnnotation = field.getAnnotation(Excel.class);
        if (excelAnnotation != null) {
            return excelAnnotation.dictType();
        }

        return null;
    }
}
