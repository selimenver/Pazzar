package com.pazzar.exceptions;

import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> checkIfInvalid(MethodArgumentNotValidException exception){
        Map<String, String> err = new HashMap<>();

        for (FieldError error : exception.getBindingResult().getFieldErrors()){
            err.put(error.getField(), error.getDefaultMessage());
        }

        return err;
    }
}
