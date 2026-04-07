package com.yunqi.starter.satoken.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录用户身份权限
 *
 * @author Nexus
 */
@Data
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 密码
     */
    private String password;

    /**
     * 用户类型（sys_user 系统用户）
     */
    private String userType;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 角色ID集合
     */
    private Set<Long> roleIds = new HashSet<>();

    /**
     * 角色权限标识集合
     */
    private Set<String> rolePermission = new HashSet<>();

    /**
     * 菜单权限集合
     */
    private Set<String> permission = new HashSet<>();

    /**
     * 登录IP地址
     */
    private String loginIp;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 获取登录id
     */
    public String getLoginId() {
        if (userId == null) {
            return null;
        }
        return userType + ":" + userId;
    }

    /**
     * 是否为超级管理员
     *
     * @return 结果
     */
    public boolean isSuperAdmin() {
        return userId != null && 1L == userId;
    }

}
