package com.audit.utils.api;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class APIGlobalExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<String>> handleException(Exception e, HttpServletRequest request) {
        log.error("Unhandled exception caught at {}", request.getRequestURI(), e);
        return ResponseEntity.internalServerError()
                .body(APIResponse.internalServerError("Internal Server Error. Please contact support team for assistance.", request.getRequestURI()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<APIResponse<String>> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(APIResponse.badRequest(e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<APIResponse<String>> handleAuthenticationException(AuthenticationException e, HttpServletRequest request) {
        return ResponseEntity.status(401).body(APIResponse.unauthorized(e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<APIResponse<String>> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.error(e.getMessage(), e.fillInStackTrace());
        return ResponseEntity.status(403).body(APIResponse.forbidden(e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(value = AuthorizationDeniedException.class)
    public ResponseEntity<APIResponse<String>> handleAuthorizationDeniedException(AuthorizationDeniedException e, HttpServletRequest request) {
        log.error(e.getMessage(), e.fillInStackTrace());
        return ResponseEntity.status(403).body(APIResponse.forbidden(e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(value = ResponseStatusException.class)
    public ResponseEntity<APIResponse<String>> handleResponseStatusException(ResponseStatusException e, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
        return ResponseEntity.status(e.getStatusCode()).body(APIResponse.status(status, e.getReason(), request.getRequestURI()));
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<APIResponse<Map<String, String>>> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        Map<String, String> errorMap = new HashMap<>();
        for (ConstraintViolation<?> violation : violations) {
            errorMap.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        APIResponse<Map<String, String>> response = APIResponse.badRequest(errorMap, request.getRequestURI());
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<APIResponse<Map<String, String>>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        Map<String, String> errorMap = new HashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errorMap.put(error.getField(), error.getDefaultMessage());
        }
        APIResponse<Map<String, String>> response = APIResponse.badRequest(errorMap, request.getRequestURI());
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(value = NoResourceFoundException.class)
    public ResponseEntity<APIResponse<String>> handleNoResourceFoundException(NoResourceFoundException e, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(APIResponse.notFound(e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<APIResponse<String>> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(APIResponse.methodNotAllowed(e.getMessage(), request.getRequestURI()));
    }


}
