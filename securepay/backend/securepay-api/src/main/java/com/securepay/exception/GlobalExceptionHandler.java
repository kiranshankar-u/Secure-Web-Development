package com.securepay.exception;

import com.securepay.service.EmailAlreadyExistsException;
import com.securepay.service.PasswordMismatchException;

// for payment exception
import com.securepay.service.IdempotencyConflictException;
import com.securepay.service.InsufficientFundsException;
import com.securepay.service.InvalidPaymentException;

import com.securepay.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// for payment exception
import org.springframework.dao.ConcurrencyFailureException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;

// for payment exception
import org.springframework.web.bind.MissingRequestHeaderException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler{
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //Status Code 409 : duplicate email
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateEmail(EmailAlreadyExistsException ex){
        return error(HttpStatus.CONFLICT, "Email already registered");
    }

    //status Code : 409 unique -contraint
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleIntegrityViolation(DataIntegrityViolationException ex){
        log.warn("Data integrity violation",ex);
        return error(HttpStatus.CONFLICT, "Request conflicts with existing data");
    }

    //status code: 400 password mismatch
    @ExceptionHandler(PasswordMismatchException.class)
    public ResponseEntity<Map<String, String>> handlePasswordMismatch(PasswordMismatchException ex){
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    //status code: 404 user or wallet not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFound(ResourceNotFoundException ex){
        return error(HttpStatus.NOT_FOUND, "Resource not found");
    }

    //status code : 400 @Valid failures
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex){
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe -> fieldErrors.putIfAbsent(fe.getField(),fe.getDefaultMessage()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Validation failed");
        body.put("fields",fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    //status code : 400 missing or malformed json body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex){
        return error(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    //status code : 400 invalid argument passed
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handelIllegalArgument(IllegalArgumentException ex){
        log.warn("Illegal argument: {}",ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, "Invalid request");
    }

    //status code : 403 authenticated but not allowed
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handelResourceNotFound(AccessDeniedException ex){
        return error(HttpStatus.FORBIDDEN, "Access Denied");
    }

    //status code : 500 unexpected behaviour
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handelUnexpected(Exception ex){
        log.error("Unexpected error while processing request",ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message){
        return ResponseEntity.status(status).body(Map.of("error",message));
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String,String>> handleInsufficientFunds(InsufficientFundsException ex){
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient funds");
    }

    @ExceptionHandler(InvalidPaymentException.class)
    public ResponseEntity<Map<String, String>> handelInvalidPayment(InvalidPaymentException ex){
        return error(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<Map<String, String>> handleIdempotencyConflict(IdempotencyConflictException ex){
        return error(HttpStatus.CONFLICT, "Idempotency key already used with a different request");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<Map<String, String>> handleConcurrency(ConcurrencyFailureException ex){
        log.warn("Concurency failure", ex);
        return error(HttpStatus.CONFLICT,"Another operation is in progress. Please retry.");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, String>> handleMissingHeader(MissingRequestHeaderException ex){
        return error(HttpStatus.BAD_REQUEST, "Missing required header: "+ ex.getHeaderName());
    }
}