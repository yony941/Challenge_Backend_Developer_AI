package com.hackerrank.sample.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador global de excepciones de negocio.
 * Unifica la forma de respuesta de errores con código HTTP, mensaje y marca de tiempo.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    
    /**
     * Maneja errores 400 (solicitudes inválidas) y 404 (recurso no encontrado)
     * provenientes de las excepciones de dominio.
     */
    @ExceptionHandler({BadResourceRequestException.class, NoSuchResourceFoundException.class})
    public ResponseEntity<Map<String, Object>> handleCustomExceptions(RuntimeException ex) {
        HttpStatus status = ex instanceof BadResourceRequestException ? HttpStatus.BAD_REQUEST : HttpStatus.NOT_FOUND;


        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", ex.getMessage());
        body.put("timestamp", LocalDateTime.now());


        return ResponseEntity.status(status).body(body);
    }
}
