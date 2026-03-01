package com.preurl.urlshortner.dto.prourl;

import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProUrlUpdateKeyRequest {
    private String shortUrl ;
    private String newShortUrl=null ;
    private String userId;
}
