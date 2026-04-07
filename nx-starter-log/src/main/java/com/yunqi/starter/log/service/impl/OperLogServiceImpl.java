package com.yunqi.starter.log.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunqi.starter.log.entity.SysOperLog;
import com.yunqi.starter.log.event.OperLogEvent;
import com.yunqi.starter.log.mapper.SysOperLogMapper;
import com.yunqi.starter.log.service.OperLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 操作日志服务实现
 *
 * @author nx
 */
@Slf4j
@Service
public class OperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements OperLogService {

    @Async
    @Override
    public void saveOperLog(OperLogEvent operLogEvent) {
        try {
            SysOperLog operLog = new SysOperLog();
            operLog.setOperId(operLogEvent.getOperId());
            operLog.setTitle(operLogEvent.getTitle());
            operLog.setBusinessType(operLogEvent.getBusinessType());
            operLog.setMethod(operLogEvent.getMethod());
            operLog.setRequestMethod(operLogEvent.getRequestMethod());
            operLog.setOperName(operLogEvent.getOperName());
            operLog.setOperUrl(operLogEvent.getOperUrl());
            operLog.setOperIp(operLogEvent.getOperIp());
            operLog.setOperLocation(operLogEvent.getOperLocation());
            operLog.setOperParam(operLogEvent.getOperParam());
            operLog.setJsonResult(operLogEvent.getJsonResult());
            operLog.setStatus(operLogEvent.getStatus());
            operLog.setErrorMsg(operLogEvent.getErrorMsg());
            operLog.setOperTime(operLogEvent.getOperTime());
            operLog.setCostTime(operLogEvent.getCostTime());
            operLog.setDeptName(operLogEvent.getDeptName());

            // 如果没有设置操作时间，使用当前时间
            if (operLog.getOperTime() == null) {
                operLog.setOperTime(new Date());
            }

            save(operLog);
            log.debug("操作日志保存成功: operId={}, title={}", operLog.getOperId(), operLog.getTitle());
        } catch (Exception e) {
            log.error("操作日志保存失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void cleanOperLog(int days) {
        if (days < 0) {
            return;
        }
        try {
            // 计算截止日期
            java.time.LocalDateTime deadline = java.time.LocalDateTime.now().minusDays(days);
            Date deadlineDate = java.sql.Timestamp.valueOf(deadline);

            // 使用 MyBatis Plus 条件删除
            lambdaUpdate()
                    .lt(SysOperLog::getOperTime, deadlineDate)
                    .remove();

            log.info("操作日志清理完成: 清理{}天前的日志", days);
        } catch (Exception e) {
            log.error("操作日志清理失败: error={}", e.getMessage(), e);
        }
    }
}
