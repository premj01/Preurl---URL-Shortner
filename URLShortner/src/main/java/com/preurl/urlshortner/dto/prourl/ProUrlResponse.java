package com.preurl.urlshortner.dto.prourl;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProUrlResponse {
    private String shortenurl;
    private String url;
    private LocalDate timeExpiry;
    private String msg;

}
