package com.preurl.urlshortner.dto.prourl;

import com.preurl.urlshortner.model.ProURLModel;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;

@Data
public class ProUrlViewToUser {
    private String shortUrl ;
    private String userId;
    private boolean isActive ;
    private String destinationUrl;
    private LocalDate timeExpiry ;
    private long remainingClicks;
    private long clickCount;
    private LocalDate LastModified ;
    private LocalDate CreatedAt ;


    public static ProUrlViewToUser convertToViewDTO(ProURLModel model , String backendUrl) {
        ProUrlViewToUser dto = new ProUrlViewToUser();
        dto.setActive(model.isActive());
        dto.setDestinationUrl(model.getDestinationUrl());
        dto.setShortUrl(backendUrl + "/" + model.getShortUrl());
        dto.setUserId(model.getUserId());
        dto.setTimeExpiry(model.getTimeExpiry());
        dto.setRemainingClicks(model.getRemainingClicks());
        dto.setClickCount(model.getClickCount());
        dto.setLastModified(model.getLastModified());
        dto.setCreatedAt(model.getCreatedAt());
        return dto;
    }
}
