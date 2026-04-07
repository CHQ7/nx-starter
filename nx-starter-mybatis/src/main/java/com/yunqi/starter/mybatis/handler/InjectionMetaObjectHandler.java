package com.yunqi.starter.mybatis.handler;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yunqi.starter.mybatis.core.domain.BaseEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;

import java.util.Date;

/**
 * MP 注入处理器
 * 自动填充 createTime、updateTime、createBy、updateBy 字段
 *
 * @author Nexus
 */
@Slf4j
public class InjectionMetaObjectHandler implements MetaObjectHandler {

    /**
     * 默认用户 ID（系统操作）
     */
    private static final Long DEFAULT_USER_ID = -1L;

    /**
     * 插入填充
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        try {
            if (ObjectUtil.isNotNull(metaObject) && metaObject.getOriginalObject() instanceof BaseEntity baseEntity) {
                Date current = new Date();

                // 填充创建时间
                if (ObjectUtil.isNull(baseEntity.getCreateTime())) {
                    baseEntity.setCreateTime(current);
                }

                // 填充更新时间
                if (ObjectUtil.isNull(baseEntity.getUpdateTime())) {
                    baseEntity.setUpdateTime(current);
                }

                // 填充创建者（待权限模块完成后，从登录用户获取）
                if (ObjectUtil.isNull(baseEntity.getCreateBy())) {
                    baseEntity.setCreateBy(DEFAULT_USER_ID);
                }

                // 填充更新者
                if (ObjectUtil.isNull(baseEntity.getUpdateBy())) {
                    baseEntity.setUpdateBy(DEFAULT_USER_ID);
                }

                // 填充逻辑删除标志
                if (ObjectUtil.isNull(baseEntity.getDelFlag())) {
                    baseEntity.setDelFlag("0");
                }
            } else {
                // 非 BaseEntity 实体，使用严格填充
                Date current = new Date();
                this.strictInsertFill(metaObject, "createTime", Date.class, current);
                this.strictInsertFill(metaObject, "updateTime", Date.class, current);
            }
        } catch (Exception e) {
            log.error("自动注入异常 => {}", e.getMessage(), e);
        }
    }

    /**
     * 更新填充
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        try {
            if (ObjectUtil.isNotNull(metaObject) && metaObject.getOriginalObject() instanceof BaseEntity baseEntity) {
                // 填充更新时间
                Date current = new Date();
                baseEntity.setUpdateTime(current);

                // 填充更新者（待权限模块完成后，从登录用户获取）
                if (ObjectUtil.isNull(baseEntity.getUpdateBy())) {
                    baseEntity.setUpdateBy(DEFAULT_USER_ID);
                }
            } else {
                // 非 BaseEntity 实体，使用严格填充
                this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
            }
        } catch (Exception e) {
            log.error("自动注入异常 => {}", e.getMessage(), e);
        }
    }

}
