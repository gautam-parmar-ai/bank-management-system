package com.gautam.bank.exception;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
    

    //Excetopion handling

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound
    (
        ResourceNotFoundException exception, HttpServletRequest request){

            ApiError error = new ApiError(HttpStatus.NOT_FOUND.value(),
                        HttpStatus.NOT_FOUND.getReasonPhrase(),
                        exception.getMessage(), 
                        request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException exception, HttpServletRequest request){
                String message = exception.getBindingResult()
                .getFieldErrors().stream().map(error -> error.getDefaultMessage()).collect(Collectors.joining(", "));

                ApiError error = new ApiError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), message, request.getRequestURI()
            );

            return ResponseEntity.badRequest().body(error);

            }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiError> handleGeneralException(Exception exception, HttpServletRequest request){
            logger.error("Unexpected error occurred at: {}", request.getRequestURI(), exception);
            ApiError error = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(), HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occured", request.getRequestURI()
                );

             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }

        @ExceptionHandler(BusinessRuleException.class)
        public ResponseEntity<ApiError> handleBusinessRule(
            BusinessRuleException exception, HttpServletRequest request) {

                ApiError error = new ApiError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), exception.getMessage(), request.getRequestURI());

                return ResponseEntity.badRequest().body(error);
        }
        
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

}
