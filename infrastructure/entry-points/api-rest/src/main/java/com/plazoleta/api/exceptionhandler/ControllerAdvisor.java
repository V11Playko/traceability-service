package com.plazoleta.api.exceptionhandler;

import com.plazoleta.model.exception.TraceabilityNotFoundException;
import com.plazoleta.model.exception.TraceabilityNotFromClientException;
import com.plazoleta.model.exception.TraceabilityStorageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.plazoleta.api.config.Constants.RESPONSE_ERROR_MESSAGE_KEY;
import static com.plazoleta.api.config.Constants.TRACEABILITY_NOT_FOUND_MESSAGE;
import static com.plazoleta.api.config.Constants.TRACEABILITY_NOT_FROM_CLIENT_MESSAGE;
import static com.plazoleta.api.config.Constants.TRACEABILITY_STORAGE_FAILED_MESSAGE;

@ControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(TraceabilityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityNotFoundException(
            TraceabilityNotFoundException traceabilityNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, TRACEABILITY_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(TraceabilityNotFromClientException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityNotFromClientException(
            TraceabilityNotFromClientException traceabilityNotFromClientException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, TRACEABILITY_NOT_FROM_CLIENT_MESSAGE));
    }

    @ExceptionHandler(TraceabilityStorageException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityStorageException(
            TraceabilityStorageException traceabilityStorageException) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, TRACEABILITY_STORAGE_FAILED_MESSAGE));
    }
}
