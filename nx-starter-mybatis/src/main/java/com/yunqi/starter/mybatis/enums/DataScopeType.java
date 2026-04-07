package com.yunqi.starter.mybatis.enums;

import lombok.Getter;

/**
 * 数据权限范围枚举
 *
 * @author nx
 */
@Getter
public enum DataScopeType {

    /**
     * 全部数据权限
     */
    ALL("1", "全部数据权限"),

    /**
     * 本部门数据权限
     */
    DEPT("2", "本部门数据权限"),

    /**
     * 本部门及以下数据权限
     */
    DEPT_AND_CHILD("3", "本部门及以下数据权限"),

    /**
     * 仅本人数据权限
     */
    SELF("4", "仅本人数据权限"),

    /**
     * 自定义数据权限
     */
    CUSTOM("5", "自定义数据权限");

    private final String code;
    private final String desc;

    DataScopeType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DataScopeType getByCode(String code) {
        for (DataScopeType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
