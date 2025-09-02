package com.audit.utils.api;

import static com.audit.config.constants.TokenConstants.NAIROBI_ZONE_ID;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;


@Slf4j
public record APIResponse<T>(String requestId, T data, int status, String path, String timestamp) {
   public APIResponse(T data, HttpStatus status, String path) {
        this(MDC.get("TransactionID"), data, status.value(), path, ZonedDateTime.now(NAIROBI_ZONE_ID).format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ")
        ));
        MDC.put("LogType", "Response");
        MDC.put("ResponseCode", String.valueOf(status.value()));
        log.info("{} completed with status: {}", path, status.value());
    }

    public static <T> APIResponse<T> created(T data, String path) {
        return new APIResponse<>(data, HttpStatus.CREATED, path);
    }

    public static <T> APIResponse<T> ok(T data, String path) {
        return new APIResponse<>(data, HttpStatus.OK, path);
    }

    public static <T> APIResponse<T> noContent(String path) {
        return new APIResponse<>(null, HttpStatus.NO_CONTENT, path);
    }

    public static <T> APIResponse<T> noContent(T data, String path) {
        return new APIResponse<>(data, HttpStatus.NO_CONTENT, path);
    }

    public static <T> APIResponse<T> badRequest(T data, String path) {
        return new APIResponse<>(data, HttpStatus.BAD_REQUEST, path);
    }

    public static <T> APIResponse<T> unauthorized(T data, String path) {
        return new APIResponse<>(data, HttpStatus.UNAUTHORIZED, path);
    }

    public static <T> APIResponse<T> forbidden(T data, String path) {
        return new APIResponse<>(data, HttpStatus.FORBIDDEN, path);
    }

    public static <T> APIResponse<T> notFound(T data, String path) {
        return new APIResponse<>(data, HttpStatus.NOT_FOUND, path);
    }

    public static <T> APIResponse<T> internalServerError(T data, String path) {
        return new APIResponse<>(data, HttpStatus.INTERNAL_SERVER_ERROR, path);
    }

    public static <T> APIResponse<T> serviceUnavailable(T data, String path) {
        return new APIResponse<>(data, HttpStatus.SERVICE_UNAVAILABLE, path);
    }

    public static <T> APIResponse<T> error(T data, String path) {
        return new APIResponse<>(data, HttpStatus.INTERNAL_SERVER_ERROR, path);
    }

    public static <T> APIResponse<T> status(HttpStatus status, T data, String path) {
        return new APIResponse<>(data, status, path);
    }

    public static APIResponse<String> methodNotAllowed(String data, String requestURI) {
        return new APIResponse<>(data, HttpStatus.METHOD_NOT_ALLOWED, requestURI);
    }

    public String toJsonString() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            log.error("Error serializing APIResponse to JSON", e);
            return "{}";
        }
    }

}
