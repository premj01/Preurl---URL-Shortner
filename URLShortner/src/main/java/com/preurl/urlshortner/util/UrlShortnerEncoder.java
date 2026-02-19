package com.preurl.urlshortner.util;

import org.springframework.stereotype.Component;


public class UrlShortnerEncoder {

    private UrlShortnerEncoder(){
        throw  new UnsupportedOperationException("This is utility class and can not be instanciated");
    }

    public static String encodeurl(long id){
        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();

        if (id == 0) return String.valueOf(characters.charAt(0));

        while (id > 0) {
            sb.append(characters.charAt((int) (id % 52)));
            id /= 52;
        }

        return sb.reverse().toString();
    }
}
