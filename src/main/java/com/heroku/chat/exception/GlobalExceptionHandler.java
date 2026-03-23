package com.heroku.chat.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ExceptionResponse> handleCustomException(CustomException ex, HttpServletRequest request) {
        ExceptionOm exceptionOm = ex.getExceptionOm();
        
        log.warn("CustomException: {} - {}", exceptionOm.name(), exceptionOm.val());
        
        ExceptionResponse response = ExceptionResponse.builder()
                .description(exceptionOm.val())
                .message(exceptionOm.val())
                .messageCode(exceptionOm.name())
                .path(request.getRequestURI())
                .status(exceptionOm.getStatus().value())
                .timestamp(System.currentTimeMillis())
                .build();
                
        return ResponseEntity.status(exceptionOm.getStatus()).body(response);
    }
    
    // (Optional) Catch All cho các exceptions không lường trước
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled Exception: ", ex);
        
        ExceptionResponse response = ExceptionResponse.builder()
                .description(ex.getMessage() != null ? ex.getMessage() : ExceptionOm.INTERNAL_SERVER_ERROR.val())
                .message(ExceptionOm.INTERNAL_SERVER_ERROR.val())
                .messageCode(ExceptionOm.INTERNAL_SERVER_ERROR.name())
                .path(request.getRequestURI())
                .status(ExceptionOm.INTERNAL_SERVER_ERROR.getStatus().value())
                .timestamp(System.currentTimeMillis())
                .build();
                
        return ResponseEntity.status(ExceptionOm.INTERNAL_SERVER_ERROR.getStatus()).body(response);
    }
}
