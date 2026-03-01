package com.preurl.urlshortner.dto.prourl;

import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProUrlUpdateRequest {
//    public enum ActiveStatus{
//        ACTIVE,DEACTIVE,NULL
//    }
    private String shortUrl ;
    private String NewshortUrl ;
    private String userId;
    private String isActive = null;
    private String destinationUrl= null;
    private LocalDate timeExpiry = null;
    private long remainingClicks = -2; // false alarm
    private String password = null;

}
