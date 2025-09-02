package com.audit.utils.api;

import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.audit.config.APIEncryptionConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import com.audit.config.security.crypto.HybridEncryption;


@Slf4j
@RequiredArgsConstructor
//@RestControllerAdvice
public class EncryptionAdvice implements ResponseBodyAdvice<Object>{

    private final APIEncryptionConfig encryptionConfig;
    private ObjectMapper mapper = new ObjectMapper();

    @SneakyThrows
    @Override
    public Object beforeBodyWrite(Object apiResponse, MethodParameter returnType, MediaType mediaType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        ResolvableType resolvableType = ResolvableType.forMethodParameter(returnType);
        Class<?> genericInnerType = resolvableType.getGeneric(0).resolve();
        String type = genericInnerType.getName();
        String payload;
        try {
            payload = mapper.writeValueAsString(apiResponse);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }

        APIPayload apiPayload = new APIPayload(type,payload);

        return HybridEncryption.encrypt(apiPayload,encryptionConfig.getPublicKey());

    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Intercept only APIResponse<?>
        return APIResponse.class.isAssignableFrom(returnType.getParameterType());
    }
    
}
