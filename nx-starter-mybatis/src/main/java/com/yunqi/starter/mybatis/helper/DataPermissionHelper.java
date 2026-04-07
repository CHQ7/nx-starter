package com.yunqi.starter.mybatis.helper;

import com.yunqi.starter.mybatis.annotation.DataPermission;
import com.yunqi.starter.mybatis.enums.DataScopeType;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据权限辅助类
 * <p>
 * 提供数据权限相关的上下文管理和工具方法
 *
 * @author nx
 */
@Slf4j
public class DataPermissionHelper {

    private static final Map<String, DataPermission> DATA_PERMISSION_CACHE = new ConcurrentHashMap<>();

    // ThreadLocal存储当前线程的数据权限上下文
    private static final ThreadLocal<DataContext> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 数据权限上下文
     */
    public static class DataContext {
        private DataScopeType dataScope;
        private Long userId;
        private Long deptId;
        private List<Long> childDeptIds;
        private Expression customExpression;

        public DataScopeType getDataScope() {
            return dataScope;
        }

        public void setDataScope(DataScopeType dataScope) {
            this.dataScope = dataScope;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getDeptId() {
            return deptId;
        }

        public void setDeptId(Long deptId) {
            this.deptId = deptId;
        }

        public List<Long> getChildDeptIds() {
            return childDeptIds;
        }

        public void setChildDeptIds(List<Long> childDeptIds) {
            this.childDeptIds = childDeptIds;
        }

        public Expression getCustomExpression() {
            return customExpression;
        }

        public void setCustomExpression(Expression customExpression) {
            this.customExpression = customExpression;
        }
    }

    /**
     * 获取当前上下文
     */
    public static DataContext getContext() {
        return CONTEXT_HOLDER.get();
    }

    /**
     * 设置上下文
     */
    public static void setContext(DataContext context) {
        CONTEXT_HOLDER.set(context);
    }

    /**
     * 清除上下文
     */
    public static void clearContext() {
        CONTEXT_HOLDER.remove();
    }

    /**
     * 获取数据权限范围
     */
    public static DataScopeType getDataScope() {
        DataContext context = CONTEXT_HOLDER.get();
        return context != null ? context.getDataScope() : null;
    }

    /**
     * 设置数据权限范围
     */
    public static void setDataScope(DataScopeType dataScope) {
        DataContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new DataContext();
            CONTEXT_HOLDER.set(context);
        }
        context.setDataScope(dataScope);
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        DataContext context = CONTEXT_HOLDER.get();
        return context != null ? context.getUserId() : null;
    }

    /**
     * 设置用户ID
     */
    public static void setUserId(Long userId) {
        DataContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new DataContext();
            CONTEXT_HOLDER.set(context);
        }
        context.setUserId(userId);
    }

    /**
     * 获取部门ID
     */
    public static Long getDeptId() {
        DataContext context = CONTEXT_HOLDER.get();
        return context != null ? context.getDeptId() : null;
    }

    /**
     * 设置部门ID
     */
    public static void setDeptId(Long deptId) {
        DataContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new DataContext();
            CONTEXT_HOLDER.set(context);
        }
        context.setDeptId(deptId);
    }

    /**
     * 获取子部门ID列表
     */
    public static List<Long> getChildDeptIds() {
        DataContext context = CONTEXT_HOLDER.get();
        return context != null ? context.getChildDeptIds() : null;
    }

    /**
     * 设置子部门ID列表
     */
    public static void setChildDeptIds(List<Long> childDeptIds) {
        DataContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new DataContext();
            CONTEXT_HOLDER.set(context);
        }
        context.setChildDeptIds(childDeptIds);
    }

    /**
     * 获取自定义表达式
     */
    public static Expression getCustomExpression() {
        DataContext context = CONTEXT_HOLDER.get();
        return context != null ? context.getCustomExpression() : null;
    }

    /**
     * 设置自定义表达式
     */
    public static void setCustomExpression(Expression customExpression) {
        DataContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new DataContext();
            CONTEXT_HOLDER.set(context);
        }
        context.setCustomExpression(customExpression);
    }

    /**
     * 缓存数据权限注解
     */
    public static void cacheDataPermission(String methodId, DataPermission dataPermission) {
        DATA_PERMISSION_CACHE.put(methodId, dataPermission);
    }

    /**
     * 获取数据权限注解
     */
    public static DataPermission getDataPermission(String methodId) {
        return DATA_PERMISSION_CACHE.get(methodId);
    }

    /**
     * 忽略数据权限（用于特殊场景）
     */
    public static void ignorePermission(Runnable runnable) {
        DataContext oldContext = CONTEXT_HOLDER.get();
        try {
            DataContext newContext = new DataContext();
            newContext.setDataScope(DataScopeType.ALL);
            CONTEXT_HOLDER.set(newContext);
            runnable.run();
        } finally {
            if (oldContext != null) {
                CONTEXT_HOLDER.set(oldContext);
            } else {
                CONTEXT_HOLDER.remove();
            }
        }
    }
}
