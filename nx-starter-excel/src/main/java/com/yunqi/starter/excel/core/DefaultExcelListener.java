package com.yunqi.starter.excel.core;

import cn.idev.excel.context.AnalysisContext;
import cn.idev.excel.event.AnalysisEventListener;
import cn.idev.excel.exception.ExcelDataConvertException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 默认Excel导入监听器
 *
 * @param <T> 数据类型
 * @author nx
 */
@Slf4j
public class DefaultExcelListener<T> extends AnalysisEventListener<T> {

    /**
     * 默认批量处理大小
     */
    private static final int BATCH_COUNT = 100;

    /**
     * 缓存数据列表
     */
    private final List<T> cachedDataList = new ArrayList<>();

    /**
     * 导入结果
     */
    @Getter
    private final ExcelResult<T> result = new ExcelResult<>();

    /**
     * 批量处理器
     */
    private final Consumer<List<T>> batchConsumer;

    /**
     * 是否启用批量处理
     */
    private final boolean enableBatch;

    public DefaultExcelListener() {
        this.enableBatch = false;
        this.batchConsumer = null;
    }

    public DefaultExcelListener(Consumer<List<T>> batchConsumer) {
        this.enableBatch = true;
        this.batchConsumer = batchConsumer;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex();
        result.setTotalCount(rowIndex);

        try {
            if (enableBatch) {
                cachedDataList.add(data);
                if (cachedDataList.size() >= BATCH_COUNT) {
                    processBatch();
                }
            } else {
                result.addSuccess(data);
            }
        } catch (Exception e) {
            log.error("Excel第{}行数据处理失败: {}", rowIndex + 1, e.getMessage());
            result.addError(rowIndex + 1, e.getMessage());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (enableBatch && !cachedDataList.isEmpty()) {
            processBatch();
        }
        log.info("Excel导入完成，总行数：{}，成功：{}，失败：{}",
                result.getTotalCount(), result.getSuccessCount(), result.getErrorCount());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex() + 1;
        String errorMsg;

        if (exception instanceof ExcelDataConvertException convertException) {
            errorMsg = String.format("第%d行第%d列数据转换失败：%s",
                    rowIndex,
                    convertException.getColumnIndex() + 1,
                    convertException.getMessage());
        } else {
            errorMsg = String.format("第%d行处理失败：%s", rowIndex, exception.getMessage());
        }

        log.error(errorMsg, exception);
        result.addError(rowIndex, errorMsg);
    }

    private void processBatch() {
        try {
            batchConsumer.accept(new ArrayList<>(cachedDataList));
            cachedDataList.forEach(result::addSuccess);
        } catch (Exception e) {
            log.error("批量处理失败: {}", e.getMessage());
            cachedDataList.forEach(data -> result.addError(0, e.getMessage()));
        }
        cachedDataList.clear();
    }
}
