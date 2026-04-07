package com.yunqi.starter.satoken.handler;

import cn.dev33.satoken.exception.*;
import cn.dev33.satoken.util.SaResult;
import com.yunqi.starter.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Sa-Token 全局异常处理
 *
 * @author Nexus
 */
@Slf4j
@RestControllerAdvice
public class SaTokenExceptionHandler {

    /**
     * 未登录异常
     */
    @ExceptionHandler(NotLoginException.class)
    public R<Void> handlerException(NotLoginException e) {
        log.error("未登录: {}", e.getMessage());
        String message;
        switch (e.getType()) {
            case NotLoginException.NOT_TOKEN:
                message = "未提供Token";
                break;
            case NotLoginException.INVALID_TOKEN:
                message = "Token无效";
                break;
            case NotLoginException.TOKEN_TIMEOUT:
                message = "Token已过期";
                break;
            case NotLoginException.BE_REPLACED:
                message = "Token已被顶下线";
                break;
            case NotLoginException.KICK_OUT:
                message = "Token已被踢下线";
                break;
            default:
                message = "当前会话未登录";
                break;
        }
        return R.fail(401, message);
    }

    /**
     * 角色权限异常
     */
    @ExceptionHandler(NotRoleException.class)
    public R<Void> handlerException(NotRoleException e) {
        log.error("无此角色权限: {}", e.getMessage());
        return R.fail(403, "无此角色权限：" + e.getRole());
    }

    /**
     * 权限码异常
     */
    @ExceptionHandler(NotPermissionException.class)
    public R<Void> handlerException(NotPermissionException e) {
        log.error("无此权限: {}", e.getMessage());
        return R.fail(403, "无此权限：" + e.getPermission());
    }

    /**
     * 封禁异常
     */
    @ExceptionHandler(DisableServiceException.class)
    public R<Void> handlerException(DisableServiceException e) {
        log.error("账号被封禁: {}", e.getMessage());
        return R.fail(403, "账号被封禁：" + e.getDisableTime() + "秒后解封");
    }

}
