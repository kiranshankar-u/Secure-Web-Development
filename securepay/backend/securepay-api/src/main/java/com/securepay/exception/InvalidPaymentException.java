package com.securepay.service;

public class InvalidPaymentException extends RuntimeException{
    public InvalidPaymentException(String message){
        super(message);
    }
}