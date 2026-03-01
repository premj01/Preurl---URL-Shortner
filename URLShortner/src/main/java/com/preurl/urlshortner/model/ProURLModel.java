package com.preurl.urlshortner.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;

@Entity
@Data
public class ProURLModel {
    @Id
    private String shortUrl ;

    @Column(nullable = false )
    private String userId;

    private boolean isActive= true;

    private String destinationUrl= null;
    private LocalDate timeExpiry;
//    if not then value is (-1)
    private long remainingClicks = -1;
    private String passHash = null;
    private long clickCount = 0;

    private LocalDate LastModified = LocalDate.now();
    private LocalDate CreatedAt = LocalDate.now();


}

