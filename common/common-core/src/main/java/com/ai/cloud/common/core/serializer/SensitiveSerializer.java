package com.ai.cloud.common.core.serializer;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;

import com.ai.cloud.common.core.annotation.Sensitive;
import com.ai.cloud.common.core.enums.DesensitizedType;

import lombok.extern.slf4j.Slf4j;

/**
 * 敏感数据脱敏序列化器 在 JSON 序列化时根据 @Sensitive 注解自动脱敏
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
public class SensitiveSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private DesensitizedType type;

    public SensitiveSerializer() {}

    public SensitiveSerializer(DesensitizedType type) {
        this.type = type;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers)
            throws IOException {
        if (type != null && value != null) {
            gen.writeString(type.getDesensitizer().apply(value));
        } else {
            gen.writeString(value);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property)
            throws JsonMappingException {
        if (property != null) {
            // 获取字段上的 @Sensitive 注解
            Sensitive sensitive = property.getAnnotation(Sensitive.class);
            if (sensitive != null) {
                return new SensitiveSerializer(sensitive.type());
            }
        }
        return prov.findValueSerializer(property.getType(), property);
    }
}
