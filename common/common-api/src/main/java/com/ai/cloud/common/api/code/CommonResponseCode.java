package com.ai.cloud.common.api.code;

/**
 * 通用响应码枚举
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public enum CommonResponseCode implements IResponseCode {
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),
    ACCEPTED(202, "请求已接受"),
    NO_CONTENT(204, "无内容"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "方法不允许"),
    CONFLICT(409, "资源冲突"),
    GONE(410, "资源已删除"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),
    UNPROCESSABLE_ENTITY(422, "无法处理的实体"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    NOT_IMPLEMENTED(501, "未实现"),
    BAD_GATEWAY(502, "网关错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),
    PARAM_ERROR(1001, "参数校验失败"),
    BUSINESS_ERROR(1002, "业务处理失败"),
    DATA_NOT_FOUND(1003, "数据不存在"),
    DATA_ALREADY_EXISTS(1004, "数据已存在"),
    OPERATION_FAILED(1005, "操作失败"),
    TOKEN_INVALID(1006, "Token 无效"),
    TOKEN_EXPIRED(1007, "Token 已过期"),
    PERMISSION_DENIED(1008, "权限不足"),
    ACCOUNT_DISABLED(1009, "账号已禁用"),
    ACCOUNT_LOCKED(1010, "账号已锁定"),
    PASSWORD_ERROR(1011, "密码错误"),
    VERIFICATION_CODE_ERROR(1012, "验证码错误"),
    VERIFICATION_CODE_EXPIRED(1013, "验证码已过期");

    private final int code;
    private final String message;

    CommonResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
