package com.yunqi.starter.log.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunqi.starter.log.entity.SysLoginLog;
import com.yunqi.starter.log.event.LoginLogEvent;

/**
 * 登录日志服务
 *
 * @author nx
 */
public interface LoginLogService extends IService<SysLoginLog> {

    /**
     * 保存登录日志
     *
     * @param loginLogEvent 登录日志事件
     */
    void saveLoginLog(LoginLogEvent loginLogEvent);

    /**
     * 清理指定日期前的登录日志
     *
     * @param days 保留天数，清理此日期前的日志
     */
    void cleanLoginLog(int days);
}
