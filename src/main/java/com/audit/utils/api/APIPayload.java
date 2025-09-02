package com.audit.utils.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

public record APIPayload(String type, String payload) {
    
    public <T> APIResponse<T> payload(ObjectMapper mapper) throws ClassNotFoundException, JsonProcessingException {
        Class<?> payloadClass = Class.forName(type);
        JavaType javaType = mapper.getTypeFactory().constructParametricType(APIResponse.class, payloadClass);

        return mapper.readValue(payload, javaType);
    }

}
