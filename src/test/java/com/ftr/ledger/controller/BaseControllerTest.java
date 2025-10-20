package com.ftr.ledger.controller;

import com.ftr.ledger.controller.response.ErrorResponse;
import com.ftr.ledger.controller.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseControllerTest {

    @InjectMocks
    private BaseController baseController;

    @Test
    void handleValidationExceptions_ShouldReturnBadRequest() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
        
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("testObject", "field1", "Field 1 is required");
        FieldError fieldError2 = new FieldError("testObject", "field2", "Field 2 must be positive");
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));
        
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);
        
        ResponseEntity<Response> response = baseController.handleValidationExceptions(exception, request);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getMessage());
        assertEquals("BAD_REQUEST", response.getBody().getResponseCode());
        assertNotNull(response.getBody().getErrors());
        assertEquals(1, response.getBody().getErrors().size());
        
        ErrorResponse errorResponse = response.getBody().getErrors().get(0);
        assertEquals("400", errorResponse.getCode());
        assertTrue(errorResponse.getMessage().contains("Field 1 is required"));
        assertTrue(errorResponse.getMessage().contains("Field 2 must be positive"));
    }

    @Test
    void handleMessageNotReadableException_ShouldReturnBadRequest() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
        
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);
        when(exception.getMessage()).thenReturn("Malformed JSON");
        
        ResponseEntity<Response> response = baseController.handleMessageNotReadableException(exception, request);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getMessage());
        assertEquals("BAD_REQUEST", response.getBody().getResponseCode());
        assertNotNull(response.getBody().getErrors());
        assertEquals(1, response.getBody().getErrors().size());
        
        ErrorResponse errorResponse = response.getBody().getErrors().get(0);
        assertEquals("400", errorResponse.getCode());
        assertEquals("Malformed request body or invalid JSON format", errorResponse.getMessage());
    }

    @Test
    void handleIllegalArgumentException_ShouldReturnBadRequest() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
        
        IllegalArgumentException exception = new IllegalArgumentException("Invalid parameter value");
        
        ResponseEntity<Response> response = baseController.handleIllegalArgumentException(exception, request);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getMessage());
        assertEquals("BAD_REQUEST", response.getBody().getResponseCode());
        assertNotNull(response.getBody().getErrors());
        assertEquals(1, response.getBody().getErrors().size());
        
        ErrorResponse errorResponse = response.getBody().getErrors().get(0);
        assertEquals("400", errorResponse.getCode());
        assertEquals("Invalid request: Invalid parameter value", errorResponse.getMessage());
    }

    @Test
    void handleException_ShouldReturnInternalServerError() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
        
        RuntimeException exception = new RuntimeException("Unexpected error");
        
        Response response = baseController.handleException(exception, request);
        
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatus());
        assertEquals("Internal Server Error", response.getMessage());
        assertEquals("INTERNAL_SERVER_ERROR", response.getResponseCode());
        assertNotNull(response.getErrors());
        assertEquals(1, response.getErrors().size());
        
        ErrorResponse errorResponse = response.getErrors().get(0);
        assertEquals("500", errorResponse.getCode());
        assertEquals("An unexpected error occurred", errorResponse.getMessage());
    }

    @Test
    void handleValidationExceptions_WithEmptyFieldErrors_ShouldReturnBadRequest() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.emptyList());
        
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);
        
        ResponseEntity<Response> response = baseController.handleValidationExceptions(exception, request);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getMessage());
        assertEquals("BAD_REQUEST", response.getBody().getResponseCode());
        assertNotNull(response.getBody().getErrors());
        assertEquals(1, response.getBody().getErrors().size());
        
        ErrorResponse errorResponse = response.getBody().getErrors().get(0);
        assertEquals("400", errorResponse.getCode());
        assertEquals("Validation failed: ", errorResponse.getMessage());
    }
}
