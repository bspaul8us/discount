package com.vz.dcm.discount.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@ControllerAdvice
public class DiscountExceptionHandler {

        // Handle specific exception
        @ExceptionHandler(DiscountException.class)
        public ResponseEntity<?> handleCustomException(DiscountException ex, WebRequest request) {
            ResponseDetails responseDetails = new ResponseDetails(ex.getMessage(), request.getDescription(false));
            return new ResponseEntity<>(responseDetails, HttpStatus.BAD_REQUEST);
        }

        // Handle global exceptions (e.g., RuntimeException)
        @ExceptionHandler(Exception.class)
        public ResponseEntity<?> handleGlobalException(Exception ex, WebRequest request) {
            ResponseDetails responseDetails = new ResponseDetails(ex.getMessage(), request.getDescription(false));
            return new ResponseEntity<>(responseDetails, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
