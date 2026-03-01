package com.preurl.urlshortner.dto.error;

public record ErrorResponseMsg(
    int status,
    String message,
    long timestamp
) {
    public static class Builder{
        private int status;
        private String message;
        private final long timestamp =System.currentTimeMillis();

        public Builder status(int status){
            this.status = status;
            return this;
        }
        public Builder message(String message){
            this.message = message;
            return this;
        }

        public ErrorResponseMsg build(){
            return new ErrorResponseMsg(status,message,timestamp);
        }
    }

    public static Builder builder(){
        return new Builder();
    }
}
