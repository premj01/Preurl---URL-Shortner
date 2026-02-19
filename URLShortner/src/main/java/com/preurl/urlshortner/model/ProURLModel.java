package com.preurl.urlshortner.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;

@Entity
@Data
public class ProURLModel {
    @Id
    private String shortUrl ;

    @Column(unique = true , nullable = false )
    private String userId;

    private String destinationUrl;
    private LocalDate timeExpiry;
    private int remainingClicks;
    private String passHash;
    private long clickCount;
    private LocalDate timestamp;

}