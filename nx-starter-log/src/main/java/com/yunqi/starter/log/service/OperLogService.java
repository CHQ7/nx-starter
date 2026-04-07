package com.yunqi.starter.log.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunqi.starter.log.entity.SysOperLog;
import com.yunqi.starter.log.event.OperLogEvent;

/**
 * 操作日志服务
 *
 * @author nx
 */
public interface OperLogService extends IService<SysOperLog> {

    /**
     * 保存操作日志
     *
     * @param operLogEvent 操作日志事件
     */
    void saveOperLog(OperLogEvent operLogEvent);

    /**
     * 清理指定日期前的操作日志
     *
     * @param days 保留天数，清理此日期前的日志
     */
    void cleanOperLog(int days);
}
