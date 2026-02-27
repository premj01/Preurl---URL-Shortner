package com.preurl.urlshortner.dto.prourl;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProUrlRequest {

    private String userId;
    private String url;

    private boolean active = true;

    private LocalDate timeExpiry = LocalDate.now().plusYears(1);
    private long remainingClicks = -1;
    private String passHash = null;

    private boolean timeExpiryEnabled  = true;
    private boolean remainingClicksEnabled  = false;
    private boolean passwordEnabled  = false;

}