package com.nexus.shared.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import com.nexus.shared.domain.DomainException;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        return error("VALIDATION_ERROR", "Request validation failed", request, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Map<String, Object> handleConstraintViolation(ConstraintViolationException exception, HttpServletRequest request) {
        return error("VALIDATION_ERROR", "Request validation failed", request, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DomainException.class)
    public Map<String, Object> handleDomain(DomainException exception, HttpServletRequest request) {
        return error(exception.code(), exception.getMessage(), request, exception.status());
    }

    @ExceptionHandler(Exception.class)
    public Map<String, Object> handleGeneric(Exception exception, HttpServletRequest request) {
        return error("INTERNAL_ERROR", "Unexpected error", request, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private Map<String, Object> error(String code, String message, HttpServletRequest request, HttpStatus status) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("message", message);
        body.put("timestamp", OffsetDateTime.now());
        body.put("traceId", MDC.get("traceId"));
        body.put("status", status.value());
        return body;
    }
}
