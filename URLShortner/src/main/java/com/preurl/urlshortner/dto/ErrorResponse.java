package com.preurl.urlshortner.dto;


import java.time.LocalDateTime;

public class ErrorResponse {
    private boolean success;
    private String msg;
    private LocalDateTime timestamp;

    public ErrorResponse(String msg) {
        this.success = false;
        this.msg = msg;
        this.timestamp = LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMsg() {
        return msg;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

}
