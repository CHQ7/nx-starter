package com.yunqi.starter.log.listener;

import com.yunqi.starter.log.event.LoginLogEvent;
import com.yunqi.starter.log.event.OperLogEvent;
import com.yunqi.starter.log.service.LoginLogService;
import com.yunqi.starter.log.service.OperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 日志事件监听器
 *
 * @author nx
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogEventListener {

    private final OperLogService operLogService;
    private final LoginLogService loginLogService;

    /**
     * 监听操作日志事件
     */
    @Async
    @Order
    @EventListener(OperLogEvent.class)
    public void handleOperLogEvent(OperLogEvent event) {
        log.debug("收到操作日志事件: title={}, method={}", event.getTitle(), event.getMethod());
        operLogService.saveOperLog(event);
    }

    /**
     * 监听登录日志事件
     */
    @Async
    @Order
    @EventListener(LoginLogEvent.class)
    public void handleLoginLogEvent(LoginLogEvent event) {
        log.debug("收到登录日志事件: userName={}, status={}", event.getUserName(), event.getStatus());
        loginLogService.saveLoginLog(event);
    }
}
