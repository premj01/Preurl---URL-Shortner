package com.preurl.urlshortner.exception;

import com.preurl.urlshortner.dto.error.ErrorResponseMsg;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.util.UriComponentsBuilder;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${app.frontend.url}")
    private String frontEndUrl;

    @ExceptionHandler(ResouceNotFoundException.class)
    public ResponseEntity<?>handleNotFound(ResouceNotFoundException ex){
        return  new ResponseEntity<>( ex.getMessage(), HttpStatus.PERMANENT_REDIRECT);
    }

    @ExceptionHandler(InvalidFieldException.class)
    public ResponseEntity<ErrorResponseMsg> handleInvalidField(InvalidFieldException e){
        ErrorResponseMsg errorResponseMsg  =ErrorResponseMsg.builder()
                                                            .message(e.getMessage())
                                                            .status(HttpStatus.NOT_FOUND.value())
                                                            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseMsg);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseMsg> handleIllegalArgs(IllegalArgumentException e){
        ErrorResponseMsg errorResponseMsg  =ErrorResponseMsg.builder()
                                                            .message(e.getMessage())
                                                            .status(HttpStatus.BAD_REQUEST.value())
                                                            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseMsg);
    }



    @ExceptionHandler(RedirectionLinkNotFoundException.class)
    public ResponseEntity<ErrorResponseMsg> handleUnknownError(RuntimeException e)  {
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                .location(UriComponentsBuilder.fromUriString(frontEndUrl+"/error")
                        .queryParam("msg" , e.getMessage())
                        .build()
                        .toUri())
                .build();
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseMsg>handleRuntimeExceotions(RuntimeException e){
        ErrorResponseMsg errorResponseMsg  =ErrorResponseMsg.builder()
                .message(e.getMessage())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponseMsg);
    }
}
