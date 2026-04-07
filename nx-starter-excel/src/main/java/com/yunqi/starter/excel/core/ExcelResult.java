package com.yunqi.starter.excel.core;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel导入结果
 *
 * @param <T> 数据类型
 * @author nx
 */
@Data
public class ExcelResult<T> {

    /**
     * 导入成功的数据列表
     */
    private List<T> successList = new ArrayList<>();

    /**
     * 导入失败的数据列表
     */
    private List<ExcelError> errorList = new ArrayList<>();

    /**
     * 是否全部成功
     */
    private boolean allSuccess = true;

    /**
     * 总行数
     */
    private int totalCount = 0;

    /**
     * 成功行数
     */
    private int successCount = 0;

    /**
     * 失败行数
     */
    private int errorCount = 0;

    /**
     * 添加成功数据
     */
    public void addSuccess(T data) {
        successList.add(data);
        successCount++;
    }

    /**
     * 添加失败记录
     */
    public void addError(int rowNum, String message) {
        errorList.add(new ExcelError(rowNum, message));
        errorCount++;
        allSuccess = false;
    }

    /**
     * 设置总行数
     */
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * Excel错误记录
     */
    @Data
    public static class ExcelError {
        /**
         * 行号
         */
        private int rowNum;

        /**
         * 错误信息
         */
        private String message;

        public ExcelError(int rowNum, String message) {
            this.rowNum = rowNum;
            this.message = message;
        }
    }
}
