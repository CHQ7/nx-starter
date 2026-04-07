package com.yunqi.starter.core.constant;

/**
 * HTTP 状态码常量
 */
public class HttpStatus {

    /**
     * 200 OK - 操作成功
     */
    public static final int SUCCESS = 200;

    /**
     * 400 Bad Request - 参数错误
     */
    public static final int BAD_REQUEST = 400;

    /**
     * 401 Unauthorized - 未授权
     */
    public static final int UNAUTHORIZED = 401;

    /**
     * 403 Forbidden - 禁止访问
     */
    public static final int FORBIDDEN = 403;

    /**
     * 404 Not Found - 资源未找到
     */
    public static final int NOT_FOUND = 404;

    /**
     * 405 Method Not Allowed - 方法不允许
     */
    public static final int METHOD_NOT_ALLOWED = 405;

    /**
     * 500 Error - 系统错误
     */
    public static final int ERROR = 500;

    /**
     * 601 Warn - 警告消息（业务自定义）
     */
    public static final int WARN = 601;
}
