package com.preurl.urlshortner.exception;

import com.preurl.urlshortner.dto.ErrorResponse;
import org.aspectj.lang.reflect.DeclareErrorOrWarning;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${app.frontend.url}")
    private String frontEndUrl;

//    @ExceptionHandler(ResouceNotFoundException.class)
//    public ResponseEntity<?>handleNotFound(ResouceNotFoundException ex){
//        return  new ResponseEntity<>( ex.getMessage(), HttpStatus.PERMANENT_REDIRECT);
//    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleUnknownError(RuntimeException e)  {
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                .location(UriComponentsBuilder.fromUriString(frontEndUrl+"/error")
                        .queryParam("msg" , e.getMessage())
                        .build()
                        .toUri())
                .build();
    }
}
