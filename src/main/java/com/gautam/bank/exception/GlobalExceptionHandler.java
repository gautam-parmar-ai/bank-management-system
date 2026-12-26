package com.gautam.bank.exception;

import java.util.stream.Collectors;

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

            ApiError error = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(), HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occured", request.getRequestId()
                );

             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
        
    

}
