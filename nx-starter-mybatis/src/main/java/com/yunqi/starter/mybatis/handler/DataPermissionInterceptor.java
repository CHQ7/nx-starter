package com.yunqi.starter.mybatis.handler;

import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.parser.JsqlParserSupport;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.yunqi.starter.mybatis.annotation.DataPermission;
import com.yunqi.starter.mybatis.enums.DataScopeType;
import com.yunqi.starter.mybatis.helper.DataPermissionHelper;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.SQLException;
import java.util.List;

/**
 * 数据权限处理器
 * <p>
 * 基于MyBatis-Plus插件实现SQL级别的数据权限控制
 *
 * @author nx
 */
@Slf4j
public class DataPermissionInterceptor extends JsqlParserSupport implements InnerInterceptor {

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds,
                            ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        // 检查是否需要数据权限控制
        DataPermission dataPermission = DataPermissionHelper.getDataPermission(ms.getId());
        if (dataPermission == null) {
            return;
        }

        // 获取当前用户的数据权限范围
        DataScopeType dataScope = DataPermissionHelper.getDataScope();
        if (dataScope == null || dataScope == DataScopeType.ALL) {
            return;
        }

        // 处理SQL
        PluginUtils.MPBoundSql mpBoundSql = PluginUtils.mpBoundSql(boundSql);
        mpBoundSql.sql(parserSingle(mpBoundSql.sql(), dataPermission));
    }

    @Override
    protected void processSelect(Select select, int index, String sql, Object obj) {
        DataPermission dataPermission = (DataPermission) obj;
        if (select instanceof PlainSelect plainSelect) {
            Expression where = plainSelect.getWhere();
            Expression dataScopeCondition = buildDataScopeCondition(dataPermission, plainSelect);

            if (dataScopeCondition != null) {
                if (where == null) {
                    plainSelect.setWhere(dataScopeCondition);
                } else {
                    plainSelect.setWhere(new AndExpression(where, dataScopeCondition));
                }
            }
        }
    }

    /**
     * 构建数据权限条件
     */
    private Expression buildDataScopeCondition(DataPermission dataPermission, PlainSelect plainSelect) {
        DataScopeType dataScope = DataPermissionHelper.getDataScope();
        if (dataScope == null) {
            return null;
        }

        // 获取表别名
        Table mainTable = (Table) plainSelect.getFromItem();
        String tableAlias = mainTable.getAlias() != null ? mainTable.getAlias().getName() : mainTable.getName();

        Long userId = DataPermissionHelper.getUserId();
        Long deptId = DataPermissionHelper.getDeptId();
        List<Long> childDeptIds = DataPermissionHelper.getChildDeptIds();

        switch (dataScope) {
            case SELF -> {
                // 仅本人数据
                String userColumn = getFullColumnName(tableAlias, dataPermission.userIdColumn());
                return new EqualsTo(new Column(userColumn), new LongValue(userId));
            }
            case DEPT -> {
                // 本部门数据
                String deptColumn = getFullColumnName(tableAlias, dataPermission.deptIdColumn());
                return new EqualsTo(new Column(deptColumn), new LongValue(deptId));
            }
            case DEPT_AND_CHILD -> {
                // 本部门及以下数据
                String deptColumn = getFullColumnName(tableAlias, dataPermission.deptIdColumn());
                ExpressionList expressionList = new ExpressionList();
                expressionList.add(new LongValue(deptId));
                if (childDeptIds != null && !childDeptIds.isEmpty()) {
                    for (Long childDeptId : childDeptIds) {
                        expressionList.add(new LongValue(childDeptId));
                    }
                }
                return new InExpression(new Column(deptColumn), expressionList);
            }
            case CUSTOM -> {
                // 自定义数据权限（通过自定义SQL实现）
                Expression customExpression = DataPermissionHelper.getCustomExpression();
                if (customExpression != null) {
                    return new Parenthesis().withExpression(customExpression);
                }
            }
            default -> {
                return null;
            }
        }
        return null;
    }

    private String getFullColumnName(String tableAlias, String columnName) {
        return tableAlias + "." + columnName;
    }
}
