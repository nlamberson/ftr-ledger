package com.ftr.ledger.controller;

import com.ftr.ledger.controller.response.ErrorResponse;
import com.ftr.ledger.controller.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.stream.Collectors;

@RestControllerAdvice
public class BaseController {
    private static final Logger LOGGER = LogManager.getLogger(BaseController.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResponseEntity<Response> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        String validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        
        LOGGER.error("Validation failed for request path: {} - Errors: {} - Exception: {}", 
                request.getDescription(false), validationErrors, ex.getMessage(), ex);
        
        Response response = new Response();
        ErrorResponse errorResponse = new ErrorResponse(
                String.valueOf(HttpStatus.BAD_REQUEST.value()), 
                "Validation failed: " + validationErrors);
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Bad Request");
        response.setResponseCode(HttpStatus.BAD_REQUEST.getReasonPhrase());
        response.addError(errorResponse);
        
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResponseEntity<Response> handleMessageNotReadableException(
            HttpMessageNotReadableException ex, WebRequest request) {
        
        LOGGER.error("Malformed request body for path: {} - Exception: {}", 
                request.getDescription(false), ex.getMessage(), ex);
        
        Response response = new Response();
        ErrorResponse errorResponse = new ErrorResponse(
                String.valueOf(HttpStatus.BAD_REQUEST.value()), 
                "Malformed request body or invalid JSON format");
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Bad Request");
        response.setResponseCode(HttpStatus.BAD_REQUEST.getReasonPhrase());
        response.addError(errorResponse);
        
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResponseEntity<Response> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        LOGGER.error("Illegal argument for request path: {} - Error: {} - Exception: {}", 
                request.getDescription(false), ex.getMessage(), ex);
        
        Response response = new Response();
        ErrorResponse errorResponse = new ErrorResponse(
                String.valueOf(HttpStatus.BAD_REQUEST.value()), 
                "Invalid request: " + ex.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Bad Request");
        response.setResponseCode(HttpStatus.BAD_REQUEST.getReasonPhrase());
        response.addError(errorResponse);
        
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    protected Response handleException(Exception e, WebRequest request) {
        LOGGER.error("Uncaught exception for request path: {} - Exception: {}", 
                request.getDescription(false), e.getMessage(), e);
        
        Response response = new Response();
        ErrorResponse errorResponse = new ErrorResponse(
                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), 
                "An unexpected error occurred");
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMessage("Internal Server Error");
        response.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        response.addError(errorResponse);

        return response;
    }
}
