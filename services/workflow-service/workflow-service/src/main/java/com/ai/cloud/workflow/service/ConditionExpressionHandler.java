package com.ai.cloud.workflow.service;

import java.util.Map;

import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

/**
 * 条件表达式处理器 用于解析流程条件表达式
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Component
public class ConditionExpressionHandler {

    private final ExpressionParser parser = new SpelExpressionParser();

    /** 解析条件表达式 */
    public boolean evaluateCondition(String expression, Map<String, Object> variables) {

        if (expression == null || expression.trim().isEmpty()) {
            return true; // 空表达式默认为真
        }

        try {
            EvaluationContext context = new StandardEvaluationContext();

            // 设置变量
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }

            Expression exp = parser.parseExpression(expression);
            Boolean result = exp.getValue(context, Boolean.class);
            return result != null && result;
        } catch (Exception e) {
            // 解析失败时返回false
            return false;
        }
    }

    /** 计算数值表达式 */
    public Number evaluateNumberExpression(String expression, Map<String, Object> variables) {

        if (expression == null || expression.trim().isEmpty()) {
            return 0;
        }

        try {
            EvaluationContext context = new StandardEvaluationContext();

            // 设置变量
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }

            Expression exp = parser.parseExpression(expression);
            return exp.getValue(context, Number.class);
        } catch (Exception e) {
            // 解析失败时返回0
            return 0;
        }
    }
}
