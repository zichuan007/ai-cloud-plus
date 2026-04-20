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

import com.ai.cloud.common.core.annotation.DataScope;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;

import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionList;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.ParenthesedExpressionList;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;

/**
 * 数据权限拦截器 自动解析 @DataScope 注解并根据当前用户权限范围拼接 SQL 过滤条件
 * 使用 JSqlParser 构建参数化表达式，防止 SQL 注入
 *
 * @author libin
 * @version V3.0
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
        if (InterceptorIgnoreHelper.willIgnoreDataPermission(ms.getId())) {
            return;
        }

        // 2. 获取当前用户数据权限范围
        Integer dataScope = UserContextHolder.getDataScope();
        if (dataScope == null || dataScope == 1) {
            return; // 1=全部数据，无需过滤
        }

        // 3. 获取注解配置
        DataScope dataScopeAnnotation = getDataScopeAnnotation(ms);
        if (dataScopeAnnotation == null) {
            return;
        }

        // 4. 构建过滤表达式 (使用 JSqlParser 防止 SQL 注入)
        Expression whereExpression = buildWhereExpression(dataScope, dataScopeAnnotation);
        if (whereExpression != null) {
            try {
                // 解析原 SQL
                Select select = (Select) CCJSqlParserUtil.parse(boundSql.getSql());
                PlainSelect plainSelect = (PlainSelect) select.getSelectBody();

                // 拼接 AND 条件
                Expression originalWhere = plainSelect.getWhere();
                if (originalWhere != null) {
                    plainSelect.setWhere(new AndExpression(originalWhere, whereExpression));
                } else {
                    plainSelect.setWhere(whereExpression);
                }

                // 更新 SQL (使用 MetaObject 修改 BoundSql 的 sql 字段)
                MetaObject metaObject = SystemMetaObject.forObject(boundSql);
                metaObject.setValue("sql", select.toString());
            } catch (Exception e) {
                throw new SQLException("数据权限 SQL 解析失败", e);
            }
        }
    }

    /**
     * 获取 Mapper 方法或类上的 @DataScope 注解
     */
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
                    if (annotation != null) {
                        return annotation;
                    }
                }
            }

            // 尝试获取类注解
            return clazz.getAnnotation(DataScope.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 构建 SQL 过滤表达式 (使用 JSqlParser 防止 SQL 注入)
     */
    private Expression buildWhereExpression(Integer dataScope, DataScope annotation) {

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

        switch (dataScope) {
            case 2: // 本部门
                if (deptId != null) {
                    return new EqualsTo(
                            CCJSqlParserUtil.parseExpression(deptCol),
                            new LongValue(deptId));
                }
                return buildAlwaysFalse();

            case 3: // 本部门及下级
                List<Long> childDepts = UserContextHolder.getDataScopeDeptIds();
                if (childDepts != null && !childDepts.isEmpty()) {
                    return buildInExpression(deptCol, childDepts);
                } else if (deptId != null) {
                    return new EqualsTo(
                            CCJSqlParserUtil.parseExpression(deptCol),
                            new LongValue(deptId));
                }
                return buildAlwaysFalse();

            case 4: // 仅本人
                if (userId != null) {
                    return new EqualsTo(
                            CCJSqlParserUtil.parseExpression(userCol),
                            new LongValue(userId));
                }
                return buildAlwaysFalse();

            case 5: // 自定义权限
                List<Long> customDepts = UserContextHolder.getDataScopeDeptIds();
                if (customDepts != null && !customDepts.isEmpty()) {
                    return buildInExpression(deptCol, customDepts);
                }
                return buildAlwaysFalse();

            default: // 未知权限类型，默认拒绝
                return buildAlwaysFalse();
        }
    }

    /**
     * 构建 IN 表达式
     */
    private Expression buildInExpression(String column, List<Long> values) {

        List<Expression> expressions = new ArrayList<>();
        for (Long value : values) {
            expressions.add(new LongValue(value));
        }
        return new InExpression(
                CCJSqlParserUtil.parseExpression(column),
                new ParenthesedExpressionList(new ExpressionList<>(expressions)));
    }

    /**
     * 构建恒假条件 (1 = 0)
     */
    private Expression buildAlwaysFalse() {

        return new EqualsTo(new LongValue(1), new LongValue(0));
    }

}
