package com.yunqi.starter.mybatis.core.page;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页数据封装
 *
 * @author Nexus
 */
@Data
public class TableDataInfo<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 列表数据
     */
    private List<T> rows;

    /**
     * 当前页数
     */
    private long pageNum;

    /**
     * 每页记录数
     */
    private long pageSize;

    /**
     * 总页数
     */
    private long totalPage;

    public TableDataInfo() {
    }

    /**
     * 构造方法
     */
    public TableDataInfo(long total, List<T> rows) {
        this.total = total;
        this.rows = rows;
    }

    /**
     * 构造方法
     */
    public TableDataInfo(long total, List<T> rows, long pageNum, long pageSize) {
        this.total = total;
        this.rows = rows;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.totalPage = (total + pageSize - 1) / pageSize;
    }

    /**
     * 从 MyBatis-Plus 分页对象构建
     */
    public static <T> TableDataInfo<T> build(IPage<T> page) {
        return new TableDataInfo<>(page.getTotal(), page.getRecords(),
                page.getCurrent(), page.getSize());
    }

    /**
     * 从 MyBatis-Plus 分页对象构建（带转换）
     */
    public static <T, R> TableDataInfo<R> build(IPage<T> page, List<R> records) {
        return new TableDataInfo<>(page.getTotal(), records,
                page.getCurrent(), page.getSize());
    }

}
