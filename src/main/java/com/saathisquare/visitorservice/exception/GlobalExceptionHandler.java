package com.saathisquare.visitorservice.exception;

import com.saathisquare.visitorservice.util.Constants;
import com.saathisquare.visitorservice.util.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Response<String>> handleResourceNotFound(ResourceNotFoundException ex) {
        LOGGER.warn("Resource not found: {}", ex.getMessage());
        Response<String> response = new Response<>();
        response.setStatus(Constants.VALIDATION_ERROR_API_CODE);
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Response<String>> handleBusinessException(BusinessException ex) {
        LOGGER.warn("Business logic error ({}): {}", ex.getErrorCode(), ex.getMessage());
        Response<String> response = new Response<>();
        response.setStatus(ex.getErrorCode());
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<String>> handleGeneral(Exception ex) {
        LOGGER.error("An unexpected error occurred: {}", ex.getMessage(), ex);
        Response<String> response = new Response<>();
        response.setStatus(Constants.GLOBAL_ERROR_STATUS_CODE);
        response.setMessage(Constants.GLOBAL_ERROR_MESSAGE);
        response.setData(null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

