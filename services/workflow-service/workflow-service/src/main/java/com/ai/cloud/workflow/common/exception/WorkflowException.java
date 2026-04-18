package com.ai.cloud.workflow.common.exception;

/**
 * 工作流业务异常类
 * <p>用于封装工作流引擎操作过程中的业务级错误，如流程定义不存在、任务无权操作等。</p>
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
public class WorkflowException extends RuntimeException {

    /** 错误码 */
    private String code;

    public WorkflowException(String message) {
        super(message);
    }

    public WorkflowException(String code, String message) {
        super(message);
        this.code = code;
    }

    public WorkflowException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getCode() {
        return code;
    }
}
