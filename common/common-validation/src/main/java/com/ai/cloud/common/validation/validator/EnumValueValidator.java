package com.ai.cloud.common.validation.validator;

import java.lang.reflect.Method;
import java.util.Arrays;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import com.ai.cloud.common.validation.annotation.EnumValue;

/**
 * 枚举值校验器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class EnumValueValidator implements ConstraintValidator<EnumValue, Object> {

    private Class<? extends Enum<?>> enumClass;
    private String field;

    @Override
    public void initialize(EnumValue constraintAnnotation) {
        this.enumClass = constraintAnnotation.enumClass();
        this.field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        try {
            Enum<?>[] enumConstants = enumClass.getEnumConstants();

            if ("name".equals(field)) {
                return Arrays.stream(enumConstants)
                        .anyMatch(e -> e.name().equals(value.toString()));
            }

            Method method = enumClass.getMethod("get" + capitalize(field));
            return Arrays.stream(enumConstants)
                    .anyMatch(
                            e -> {
                                try {
                                    Object fieldValue = method.invoke(e);
                                    return fieldValue != null && fieldValue.equals(value);
                                } catch (Exception ex) {
                                    return false;
                                }
                            });
        } catch (Exception e) {
            return false;
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
