package com.yunqi.starter.sensitive.handler;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.yunqi.starter.sensitive.annotation.Sensitive;
import com.yunqi.starter.sensitive.core.SensitiveStrategy;

import java.io.IOException;
import java.util.Objects;

/**
 * 数据脱敏序列化处理器
 *
 * @author nx
 */
public class SensitiveHandler extends JsonSerializer<String> implements ContextualSerializer {

    private SensitiveStrategy strategy;

    public SensitiveHandler() {
    }

    public SensitiveHandler(SensitiveStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (strategy != null && value != null) {
            gen.writeString(strategy.apply(value));
        } else {
            gen.writeString(value);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        Sensitive annotation = property.getAnnotation(Sensitive.class);
        if (Objects.nonNull(annotation) && Objects.nonNull(annotation.strategy())) {
            return new SensitiveHandler(annotation.strategy());
        }
        return prov.findValueSerializer(property.getType(), property);
    }
}
