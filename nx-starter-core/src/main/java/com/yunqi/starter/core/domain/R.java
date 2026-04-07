package com.yunqi.starter.core.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果封装
 *
 * @param <T> 数据类型
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;

    /** 消息 */
    private String msg;

    /** 数据 */
    private T data;

    /** 成功状态码 */
    public static final int SUCCESS = 200;

    /** 失败状态码 */
    public static final int FAIL = 500;

    public R() {
    }

    public R(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功无数据
     */
    public static <T> R<T> ok() {
        return new R<>(SUCCESS, "操作成功");
    }

    /**
     * 成功带数据
     */
    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS, "操作成功", data);
    }

    /**
     * 成功自定义消息
     */
    public static <T> R<T> ok(String msg) {
        return new R<>(SUCCESS, msg);
    }

    /**
     * 成功自定义消息和数据
     */
    public static <T> R<T> ok(String msg, T data) {
        return new R<>(SUCCESS, msg, data);
    }

    /**
     * 失败无数据
     */
    public static <T> R<T> fail() {
        return new R<>(FAIL, "操作失败");
    }

    /**
     * 失败自定义消息
     */
    public static <T> R<T> fail(String msg) {
        return new R<>(FAIL, msg);
    }

    /**
     * 失败自定义状态码和消息
     */
    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg);
    }

    /**
     * 失败自定义状态码和消息（带数据）
     */
    public static <T> R<T> fail(int code, String msg, T data) {
        return new R<>(code, msg, data);
    }

    /**
     * 判断是否成功
     */
    public static <T> Boolean isSuccess(R<T> ret) {
        return ret != null && SUCCESS == ret.getCode();
    }

    /**
     * 判断是否失败
     */
    public static <T> Boolean isError(R<T> ret) {
        return ret == null || SUCCESS != ret.getCode();
    }
}
