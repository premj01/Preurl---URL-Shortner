package com.preurl.urlshortner.exception;

public class RedirectionLinkNotFoundException extends  RuntimeException{
    public  RedirectionLinkNotFoundException(String msg){
        super(msg);
    }
}
