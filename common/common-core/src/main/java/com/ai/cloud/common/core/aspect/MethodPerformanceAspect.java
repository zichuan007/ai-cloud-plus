package com.ai.cloud.common.core.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import brave.Span;
import brave.Tracer;

/** 方法性能监控切面 使用分布式追踪记录方法执行时间和性能数据 */
@Aspect
@Component
@Order(2) // 较高的优先级，但低于安全切面
public class MethodPerformanceAspect {

    /** 分布式追踪器（可选，如果未配置 Zipkin 则为 null） */
    @Autowired(required = false)
    private Tracer tracer;

    /**
     * 记录标注了 @PerformanceTracked 注解的方法的执行时间
     *
     * @param joinPoint 切点
     * @return 方法执行结果
     * @throws Throwable 执行异常
     */
    @Around("@annotation(com.ai.cloud.common.core.annotation.PerformanceTracked)")
    public Object monitorExecutionTime(final ProceedingJoinPoint joinPoint) throws Throwable {
        // 如果 Tracer 未配置，直接执行原方法
        if (tracer == null) {
            return joinPoint.proceed();
        }

        // 开始追踪
        Span span =
                tracer.nextSpan()
                        .name(
                                joinPoint.getSignature().getDeclaringTypeName()
                                        + "."
                                        + joinPoint.getSignature().getName())
                        .start();

        try {
            // 添加方法参数信息（根据注解配置决定是否记录）
            Object[] args = joinPoint.getArgs();
            if (args.length > 0) {
                span.tag("method.params.count", String.valueOf(args.length));
            }

            // 执行原方法
            Object result = joinPoint.proceed();

            // 记录成功结果
            span.tag("result", "success");
            return result;
        } catch (Throwable throwable) {
            // 记录异常信息
            span.tag("error", "true");
            span.tag("error.type", throwable.getClass().getSimpleName());
            span.tag("error.message", throwable.getMessage());
            throw throwable;
        } finally {
            // 结束追踪
            span.finish();
        }
    }

    /** 监控所有服务层方法的执行时间（可选，按需启用） */
    @Around(
            "execution(* com.ai.cloud..service..*(..)) &&"
                    + " !@annotation(com.ai.cloud.common.core.annotation.PerformanceTracked)")
    public Object monitorAllServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        // 如果 Tracer 未配置，直接执行原方法
        if (tracer == null) {
            return joinPoint.proceed();
        }

        // 只监控特定条件下的方法（可根据需要调整）
        if (shouldMonitorMethod(joinPoint)) {
            Span span =
                    tracer.nextSpan().name("service." + joinPoint.getSignature().getName()).start();

            try {
                Object result = joinPoint.proceed();
                span.tag("result", "success");
                return result;
            } catch (Throwable throwable) {
                span.tag("error", "true");
                span.tag("error.type", throwable.getClass().getSimpleName());
                span.tag("error.message", throwable.getMessage());
                throw throwable;
            } finally {
                span.finish();
            }
        } else {
            // 不追踪，直接执行原方法
            return joinPoint.proceed();
        }
    }

    /** 判断是否应该监控该方法 */
    private boolean shouldMonitorMethod(ProceedingJoinPoint joinPoint) {
        // 可以根据方法名、参数、返回值等条件来决定是否监控
        String methodName = joinPoint.getSignature().getName();

        // 排除某些不需要监控的方法
        return !methodName.startsWith("get")
                || // 可以根据需要调整
                joinPoint.getArgs().length > 0; // 只监控带参数的方法
    }
}
