package com.ekartela.presentation.klinik;

import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GabimetHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> nukGjendet(NoSuchElementException e) {
        return pergjigje(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> teDhenaTeGabuara(IllegalArgumentException e) {
        return pergjigje(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> gjendjeEGabuar(IllegalStateException e) {
        return pergjigje(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> paAutorizim(SecurityException e) {
        return pergjigje(HttpStatus.FORBIDDEN, e);
    }

    private ResponseEntity<Map<String, String>> pergjigje(HttpStatus status, Exception e) {
        return ResponseEntity.status(status).body(Map.of("mesazhi", e.getMessage()));
    }
}
