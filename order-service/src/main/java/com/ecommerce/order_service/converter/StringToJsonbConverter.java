package com.ecommerce.order_service.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Simple converter so Hibernate treats String fields mapped to jsonb
 * correctly when persisting to PostgreSQL.
 *
 * It assumes the String contains valid JSON text (e.g. {"a":"b"}).
 */
@Converter(autoApply = false)
public class StringToJsonbConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        // attribute is already JSON text
        return attribute;
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return dbData;
    }
}
