package com.ai.cloud.common.security.interceptor;

import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;

import com.ai.cloud.common.core.annotation.DataScope;
import com.ai.cloud.common.security.util.UserContextHolder;

import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;

/**
 * 数据权限拦截器 自动解析 @DataScope 注解并根据当前用户权限范围拼接 SQL 过滤条件
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
public class DataScopeInterceptor implements InnerInterceptor {

    @Override
    public void beforeQuery(
            Executor executor,
            MappedStatement ms,
            Object parameter,
            RowBounds rowBounds,
            ResultHandler resultHandler,
            BoundSql boundSql)
            throws SQLException {
        // 1. 检查是否忽略拦截
        if (InterceptorIgnoreHelper.willIgnoreDataPermission(ms.getId())) return;

        // 2. 获取当前用户数据权限范围
        Integer dataScope = UserContextHolder.getDataScope();
        if (dataScope == null || dataScope == 1) {
            return; // 1=全部数据，无需过滤
        }

        // 3. 获取注解配置
        DataScope dataScopeAnnotation = getDataScopeAnnotation(ms);
        if (dataScopeAnnotation == null) return;

        // 4. 构建过滤 SQL
        String sqlSegment = buildSqlSegment(dataScope, dataScopeAnnotation);
        if (sqlSegment != null && !sqlSegment.isEmpty()) {
            try {
                // 解析原 SQL
                Select select = (Select) CCJSqlParserUtil.parse(boundSql.getSql());
                PlainSelect plainSelect = (PlainSelect) select.getSelectBody();

                // 拼接 AND 条件
                Expression originalWhere = plainSelect.getWhere();
                Expression newWhere = CCJSqlParserUtil.parseCondExpression(sqlSegment);

                if (originalWhere != null) {
                    plainSelect.setWhere(new AndExpression(originalWhere, newWhere));
                } else {
                    plainSelect.setWhere(newWhere);
                }

                // 更新 SQL (使用 MetaObject 修改 BoundSql 的 sql 字段)
                MetaObject metaObject = SystemMetaObject.forObject(boundSql);
                metaObject.setValue("sql", select.toString());
            } catch (Exception e) {
                throw new SQLException("数据权限 SQL 解析失败", e);
            }
        }
    }

    /** 获取 Mapper 方法或类上的 @DataScope 注解 */
    private DataScope getDataScopeAnnotation(MappedStatement ms) {
        try {
            String id = ms.getId();
            String className = id.substring(0, id.lastIndexOf("."));
            String methodName = id.substring(id.lastIndexOf(".") + 1);

            Class<?> clazz = Class.forName(className);

            // 尝试获取方法注解
            for (Method method : clazz.getMethods()) {
                if (method.getName().equals(methodName)) {
                    DataScope annotation = method.getAnnotation(DataScope.class);
                    if (annotation != null) return annotation;
                }
            }

            // 尝试获取类注解
            return clazz.getAnnotation(DataScope.class);
        } catch (Exception e) {
            return null;
        }
    }

    /** 构建 SQL 过滤片段 */
    private String buildSqlSegment(Integer dataScope, DataScope annotation) {
        Long userId = UserContextHolder.getCurrentUserId();
        Long deptId = UserContextHolder.getCurrentDeptId();
        String deptAlias = annotation.deptAlias();
        String userAlias = annotation.userAlias();
        String deptColumn = annotation.deptColumn();
        String userColumn = annotation.userColumn();

        // 处理别名：如果为空，则直接使用列名；否则使用 别名。列名
        String deptCol =
                (deptAlias == null || deptAlias.isEmpty())
                        ? deptColumn
                        : deptAlias + "." + deptColumn;
        String userCol =
                (userAlias == null || userAlias.isEmpty())
                        ? userColumn
                        : userAlias + "." + userColumn;

        List<String> conditions = new ArrayList<>();

        switch (dataScope) {
            case 2: // 本部门
                if (deptId != null) {
                    conditions.add(deptCol + " = " + deptId);
                }
                break;
            case 3: // 本部门及下级
                // 简化处理：仅匹配本部门
                if (deptId != null) {
                    conditions.add(deptCol + " = " + deptId);
                }
                break;
            case 4: // 仅本人
                if (userId != null) {
                    conditions.add(userCol + " = " + userId);
                }
                break;
            case 5: // 自定义
                // 同样建议业务层处理，拦截器仅做标记或配合 ThreadLocal 传递 ID 列表
                break;
        }

        return conditions.isEmpty() ? null : "(" + String.join(" OR ", conditions) + ")";
    }
}
