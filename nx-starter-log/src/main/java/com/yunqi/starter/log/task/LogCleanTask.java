package com.yunqi.starter.log.task;

import com.yunqi.starter.log.service.LoginLogService;
import com.yunqi.starter.log.service.OperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 日志清理定时任务
 * <p>
 * 定期清理过期的操作日志和登录日志
 *
 * @author nx
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogCleanTask {

    private final OperLogService operLogService;
    private final LoginLogService loginLogService;

    /**
     * 操作日志保留天数，默认30天
     */
    @Value("${log.clean.oper-log-keep-days:30}")
    private int operLogKeepDays;

    /**
     * 登录日志保留天数，默认30天
     */
    @Value("${log.clean.login-log-keep-days:30}")
    private int loginLogKeepDays;

    /**
     * 是否启用日志清理，默认启用
     */
    @Value("${log.clean.enabled:true}")
    private boolean enabled;

    /**
     * 每天凌晨2点执行日志清理
     */
    @Scheduled(cron = "${log.clean.cron:0 0 2 * * ?}")
    public void cleanLogs() {
        if (!enabled) {
            log.debug("日志清理任务已禁用");
            return;
        }

        log.info("开始执行日志清理任务...");
        long startTime = System.currentTimeMillis();

        try {
            // 清理操作日志
            cleanOperLogs();

            // 清理登录日志
            cleanLoginLogs();

            long costTime = System.currentTimeMillis() - startTime;
            log.info("日志清理任务执行完成，耗时{}ms", costTime);
        } catch (Exception e) {
            log.error("日志清理任务执行失败: error={}", e.getMessage(), e);
        }
    }

    /**
     * 清理操作日志
     */
    private void cleanOperLogs() {
        if (operLogKeepDays <= 0) {
            log.debug("操作日志清理已禁用: keepDays={}", operLogKeepDays);
            return;
        }

        log.info("开始清理操作日志: 保留{}天", operLogKeepDays);
        operLogService.cleanOperLog(operLogKeepDays);
    }

    /**
     * 清理登录日志
     */
    private void cleanLoginLogs() {
        if (loginLogKeepDays <= 0) {
            log.debug("登录日志清理已禁用: keepDays={}", loginLogKeepDays);
            return;
        }

        log.info("开始清理登录日志: 保留{}天", loginLogKeepDays);
        loginLogService.cleanLoginLog(loginLogKeepDays);
    }
}
