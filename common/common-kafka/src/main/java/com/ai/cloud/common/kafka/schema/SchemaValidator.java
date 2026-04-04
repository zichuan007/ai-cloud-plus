package com.ai.cloud.common.kafka.schema;

/**
 * Schema验证器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class SchemaValidator {

    /** 验证数据是否符合Schema */
    public boolean validate(Object data, String schema) {
        // 这里可以集成具体的Schema验证库，如JSON Schema Validator
        // 当前简化实现，总是返回true
        return true;
    }

    /** 验证数据是否符合Schema */
    public ValidationResult validateWithResult(Object data, String schema) {
        boolean isValid = validate(data, schema);
        return new ValidationResult(
                isValid, isValid ? null : "Data does not match schema: " + schema);
    }

    /** 验证结果类 */
    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;

        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
