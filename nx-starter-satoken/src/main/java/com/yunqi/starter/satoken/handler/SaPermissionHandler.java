package com.yunqi.starter.satoken.handler;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.yunqi.starter.satoken.domain.LoginUser;
import com.yunqi.starter.satoken.util.LoginHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 自定义权限验证接口扩展
 *
 * @author Nexus
 */
@Slf4j
@Component
public class SaPermissionHandler implements StpInterface {

    /**
     * 返回一个账号所有的权限码集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (ObjectUtil.isNull(loginUser)) {
            return new ArrayList<>();
        }
        // 超级管理员拥有所有权限
        if (loginUser.isSuperAdmin()) {
            return List.of("*:*");
        }
        Set<String> permission = loginUser.getPermission();
        if (CollUtil.isEmpty(permission)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(permission);
    }

    /**
     * 返回一个账号所有的角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (ObjectUtil.isNull(loginUser)) {
            return new ArrayList<>();
        }
        // 超级管理员拥有所有角色
        if (loginUser.isSuperAdmin()) {
            return List.of("admin");
        }
        Set<String> rolePermission = loginUser.getRolePermission();
        if (CollUtil.isEmpty(rolePermission)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(rolePermission);
    }

}
