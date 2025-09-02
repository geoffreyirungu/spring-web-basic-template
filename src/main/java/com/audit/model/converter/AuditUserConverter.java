package com.audit.model.converter;

import com.audit.model.entity.AuditUser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;


@Converter(autoApply = false)
public class AuditUserConverter implements AttributeConverter<AuditUser,String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(AuditUser user) {
        try {
            return mapper.writeValueAsString(user);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not serialize AuditUser", e);
        }
    }

    @Override
    public AuditUser convertToEntityAttribute(String user) {
        try {
            return mapper.readValue(user, AuditUser.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not deserialize AuditUser", e);
        }
    }
    
}
