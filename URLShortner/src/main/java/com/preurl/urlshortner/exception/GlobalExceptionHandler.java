package com.preurl.urlshortner.exception;

import com.preurl.urlshortner.dto.ErrorResponse;
import org.aspectj.lang.reflect.DeclareErrorOrWarning;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
//    @ExceptionHandler(ResouceNotFoundException.class)
//    public ResponseEntity<?>handleNotFound(ResouceNotFoundException ex){
//        return  new ResponseEntity<>( , HttpStatus.PERMANENT_REDIRECT);
//    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleUnknownError(RuntimeException e){
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()) , HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
